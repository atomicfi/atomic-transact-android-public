package financial.atomic.examples.kotlin.nativepaymentshub

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import financial.atomic.transact.Config
import financial.atomic.transact.TransactResponse
import financial.atomic.transact.TransactSession
import financial.atomic.transact.api.Account
import financial.atomic.transact.api.Action
import financial.atomic.transact.api.Company
import financial.atomic.transact.api.TransactApiException
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** https://docs.atomicfi.com/paylink/guides/test-merchants#available-test-merchants */
private val TestMerchantNames = listOf("Mocky Subscription", "Mocky Aggregator", "Mocky Shopping")

/** A line in the activity log, and when it happened. */
class Event(val text: String, val time: Long = System.currentTimeMillis())

/** A search's query, and the companies it found, or null if it failed. */
class SearchResults(val query: String, val companies: List<Company>?)

/**
 * A Payments Hub in your own screens, built on [TransactSession]: create a token, connect accounts,
 * read them and run their actions. Transact opens only for the steps that need the user.
 *
 * Guide: https://docs.atomicfi.com/products/manage/implementation
 */
class PaymentsHubViewModel : ViewModel() {
  var session by mutableStateOf<TransactSession?>(null)
    private set

  /** Atomic's test merchants, which the connect screen shows before the user types. */
  var testMerchants by mutableStateOf<List<Company>>(emptyList())
    private set

  /** The latest search's results, with the query they answer. */
  var searchResults by mutableStateOf<SearchResults?>(null)
    private set

  var accounts by mutableStateOf<List<Account>>(emptyList())
    private set

  /** True while a refresh the user sees is reading accounts: a pull, or the read after Transact. */
  var refreshing by mutableStateOf(false)
    private set

  /** False until the first reads of accounts and test merchants come back. */
  val loaded: Boolean
    get() = accountsRead && merchantsRead

  private var accountsRead by mutableStateOf(false)
  private var merchantsRead by mutableStateOf(false)

  /** The company whose sign-in is opening, until Transact shows it. */
  var opening by mutableStateOf<String?>(null)
    private set

  /** True from presenting Transact until it closes. */
  var presenting by mutableStateOf(false)
    private set

  /** Accounts that ran an action. Their actions stay off until a read after it comes back. */
  var updating by mutableStateOf<Set<String>>(emptySet())
    private set

  /** Accounts whose action is still starting through the API, or still open in Transact. */
  private val running = mutableSetOf<String>()
  private var presentedFor: String? = null
  private var presented = 0
  private var cleanedUp = 0

  /** What the app has done, oldest first, for the dashboard's activity log. */
  val events = mutableStateListOf<Event>()

  private var refreshJob: Job? = null
  private var searchJob: Job? = null

  /** Step 1: start a session with a public token from your server. */
  fun start(publicToken: String) {
    // The SDK picks sandbox or production from the token.
    session =
        TransactSession(publicToken).apply {
          // Callbacks run on the main thread. Tasks can keep reporting after onCompletion.
          // https://docs.atomicfi.com/paylink/reference/transact-sdk#event-listeners
          onTaskStatusUpdate = { update ->
            events += Event("${update.company.name}: ${update.status.name.lowercase()}")
            if (update.status != Config.TaskStatusUpdate.TaskStatus.PROCESSING) refresh()
          }
          onLaunch = { opening = null }
          onCompletion = { response ->
            events += Event(describe(response))
            closed()
          }
          // Ends a presentation that closed without onCompletion. Each presentation cleans up
          // once, in order, so only the latest one's cleanup can end the current one.
          onCleanup = { if (++cleanedUp == presented && presenting) closed() }
        }
    events += Event("Created a session")
    refresh()
    loadTestMerchants()
  }

  /**
   * Step 2: find a company to connect, by search. The connect screen also offers Atomic's test
   * merchants, which exist only in sandbox.
   *
   * https://docs.atomicfi.com/paylink/reference/api#company__company-search
   */
  private fun loadTestMerchants() {
    val api = session?.apiClient ?: return
    viewModelScope.launch {
      try {
        val found = api.searchCompanies("Mocky", scopes = listOf("pay-link"))
        testMerchants = TestMerchantNames.mapNotNull { name -> found.find { it.name == name } }
      } catch (e: TransactApiException) {
        events += Event("Couldn't find the test merchants: ${e.describe()}")
      }
      merchantsRead = true
    }
  }

  fun search(query: String) {
    val api = session?.apiClient ?: return
    // Cancels the last search, so its response can't replace this one's.
    searchJob?.cancel()
    searchJob =
        viewModelScope.launch {
          val companies =
              try {
                api.searchCompanies(query, scopes = listOf("pay-link"))
              } catch (e: TransactApiException) {
                events += Event("Couldn't search companies: ${e.describe()}")
                null
              }
          searchResults = SearchResults(query, companies)
        }
  }

  /**
   * Step 3: connect an account. Transact opens at the company's sign-in page, where the user signs
   * in. In sandbox, sign in as `test-good`.
   * https://docs.atomicfi.com/paylink/guides/connect-accounts
   */
  fun connect(activity: Activity, companyId: String) {
    if (presenting) return
    // The tapped merchant shows progress until Transact is on screen.
    opening = companyId
    present(
        activity,
        Config.Task(product = Config.Product.PRESENT),
        Config.Deeplink(step = Config.Deeplink.Step.LOGIN_COMPANY, companyId = companyId),
    )
  }

  /**
   * Step 4: read the user's accounts. Actions run in the background, so this polls while an account
   * is processing. Your server can listen for webhooks instead.
   *
   * https://docs.atomicfi.com/paylink/reference/api#accounts__get-accounts
   */
  fun refresh(showProgress: Boolean = false) {
    val api = session?.apiClient ?: return
    refreshJob?.cancel()
    refreshJob =
        viewModelScope.launch {
          refreshing = showProgress
          var failures = 0
          while (true) {
            try {
              accounts = api.getAccounts(hideDisabledActions = true)
              failures = 0
              settle()
            } catch (e: TransactApiException) {
              events += Event("Couldn't read accounts: ${e.describe()}")
              accountsRead = true
              failures++
            } finally {
              refreshing = false
            }
            // Polls while an account is processing. After a failed read it also keeps trying while
            // actions are off, and waits longer each time.
            val unresolved = failures > 0 && updating.isNotEmpty()
            if (accounts.none { it.processing } && !unresolved) return@launch
            delay(5.seconds * (1 shl failures.coerceAtMost(3)))
          }
        }
  }

  /**
   * Step 5: run an action on an account. Atomic runs it through the API when it can, and in
   * Transact otherwise. https://docs.atomicfi.com/paylink/guides/execute-actions
   */
  fun run(activity: Activity, action: Action, account: Account) {
    val api = session?.apiClient ?: return
    // The account's actions stay off until a read after this action comes back.
    updating += account.id
    running += account.id
    if (!action.canInitViaApi) {
      present(activity, actionTask(action), account = account.id)
      return
    }
    viewModelScope.launch {
      try {
        // canInitViaApi can change after the action was listed, so read the account again first.
        // https://docs.atomicfi.com/paylink/guides/execute-actions#taking-an-action__execute-via-the-api
        val current = api.getAccount(account.id, hideDisabledActions = true)
        // Plan actions are on the account's expenses, so look there too.
        val latest =
            current
                ?.let { it.actions + it.expenses.flatMap { expense -> expense.actions } }
                ?.find { it.type == action.type && it.bill == action.bill }
        when {
          current?.processing == true ->
              events += Event("${account.company.name} is busy. Try again soon.")
          latest == null -> events += Event("${action.type} isn't available anymore")
          latest.canInitViaApi -> {
            // Returns once Atomic starts the action, not when it's done. It's never retried.
            api.executeAction(latest.actionId)
            events += Event("Started ${latest.type} on ${account.company.name}")
          }
          else -> {
            present(activity, actionTask(latest), account = account.id)
            return@launch
          }
        }
      } catch (e: TransactApiException) {
        // 409 means the account is already running an action.
        events += Event("Couldn't start ${action.type}: ${e.describe()}")
      }
      running -= account.id
      refresh()
    }
  }

  private fun actionTask(action: Action) =
      Config.Task(operation = Config.Product.ACTION, action = Config.UserAction(action.actionId))

  private fun present(
      activity: Activity,
      task: Config.Task,
      deeplink: Config.Deeplink? = null,
      account: String? = null,
  ) {
    val session = session ?: return
    presenting = true
    presented++
    presentedFor = account
    // session.config applies to every later presentation, so set the deeplink each time.
    session.config.deeplink = deeplink
    session.present(activity, Config.Scope.PAY_LINK, listOf(task))
  }

  /** Transact closed. Reads accounts where the user can see it, since they've likely changed. */
  private fun closed() {
    presenting = false
    opening = null
    presentedFor?.let { running -= it }
    presentedFor = null
    refresh(showProgress = true)
  }

  /** A read came back, so accounts whose action has started can turn their actions back on. */
  private fun settle() {
    accountsRead = true
    updating = updating intersect running
  }

  private fun describe(response: TransactResponse): String =
      when (response) {
        is TransactResponse.Finished -> "Finished task ${response.taskId}"
        is TransactResponse.Closed -> "Closed: ${response.reason}"
        is TransactResponse.Error -> "Couldn't open Transact: ${response.errorCode}"
      }

  private fun TransactApiException.describe(): String =
      if (this is TransactApiException.Http) "HTTP $statusCode ${serverMessage.orEmpty()}"
      else message.orEmpty()
}
