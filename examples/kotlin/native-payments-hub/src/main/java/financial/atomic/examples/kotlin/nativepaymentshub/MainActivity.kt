package financial.atomic.examples.kotlin.nativepaymentshub

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import financial.atomic.examples.kotlin.ui.Brand
import financial.atomic.examples.kotlin.ui.BrandTheme
import financial.atomic.examples.kotlin.ui.LocalOnExamples
import financial.atomic.transact.api.Account

class MainActivity : ComponentActivity() {
  private val viewModel: PaymentsHubViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Light status bar icons, over each screen's dark header.
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
    setContent {
      // The Examples button in each header closes this activity, back to the examples list.
      CompositionLocalProvider(LocalOnExamples provides ::finish) {
        BrandTheme { PaymentsHubApp(viewModel, this) }
      }
    }
  }
}

private enum class Screen {
  Start,
  Accounts,
  Connect,
  Account,
  Expense,
}

@Composable
private fun PaymentsHubApp(viewModel: PaymentsHubViewModel, activity: Activity) {
  var screen by rememberSaveable { mutableStateOf(Screen.Accounts) }
  var accountId by rememberSaveable { mutableStateOf<String?>(null) }
  // A subscription's page goes back to the dashboard or its aggregator's page, whichever opened it.
  var expenseId by rememberSaveable { mutableStateOf<String?>(null) }
  var expenseFrom by rememberSaveable { mutableStateOf(Screen.Accounts) }
  val openExpense: (Account, Account.Expense) -> Unit = { account, expense ->
    expenseFrom = screen
    accountId = account.id
    expenseId = expense.id
    screen = Screen.Expense
  }
  val shown = if (viewModel.session == null) Screen.Start else screen
  BackHandler(enabled = shown > Screen.Accounts) {
    screen = if (shown == Screen.Expense) expenseFrom else Screen.Accounts
  }

  // Connecting from the connect screen stays there until Transact closes, then shows the dashboard.
  var connectingFromConnect by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(viewModel.presenting) {
    if (viewModel.presenting) {
      connectingFromConnect = screen == Screen.Connect
    } else if (connectingFromConnect) {
      connectingFromConnect = false
      screen = Screen.Accounts
    }
  }

  AnimatedContent(
      targetState = shown,
      modifier = Modifier.fillMaxSize().background(Brand.Ink),
      // The new screen fades in over the old one, sliding from the side it comes from.
      transitionSpec = {
        val from = if (targetState > initialState) 1 else -1
        fadeIn(tween(250)) + slideInHorizontally(tween(300)) { from * it / 8 } togetherWith
            ExitTransition.KeepUntilTransitionsFinished
      },
      label = "Screen",
  ) { target ->
    when (target) {
      Screen.Start -> StartScreen(viewModel.events, onStart = viewModel::start)
      Screen.Accounts ->
          AccountsScreen(
              accounts = viewModel.accounts,
              loaded = viewModel.loaded,
              testMerchants = viewModel.testMerchants,
              events = viewModel.events,
              refreshing = viewModel.refreshing,
              opening = viewModel.opening,
              updating = viewModel.updating,
              onRefresh = { viewModel.refresh(showProgress = true) },
              onOpen = {
                accountId = it.id
                screen = Screen.Account
              },
              onOpenExpense = openExpense,
              onLink = { viewModel.connect(activity, it.company.id) },
              onConnect = { viewModel.connect(activity, it.id) },
              onAddExpenses = { screen = Screen.Connect },
          )
      Screen.Connect ->
          ConnectScreen(
              testMerchants = viewModel.testMerchants,
              searchResults = viewModel.searchResults,
              accounts = viewModel.accounts,
              opening = viewModel.opening,
              onBack = { screen = Screen.Accounts },
              onSearch = viewModel::search,
              onConnect = { viewModel.connect(activity, it.id) },
          )
      Screen.Account -> {
        val account = viewModel.accounts.find { it.id == accountId }
        if (account == null) {
          // Disconnecting removes the account.
          LaunchedEffect(Unit) { screen = Screen.Accounts }
        } else {
          AccountDetailScreen(
              account = account,
              updating = account.id in viewModel.updating,
              onBack = { screen = Screen.Accounts },
              onAction = { viewModel.run(activity, it, account) },
              onLink = { viewModel.connect(activity, account.company.id) },
              onOpenExpense = { openExpense(account, it) },
          )
        }
      }
      Screen.Expense -> {
        val account = viewModel.accounts.find { it.id == accountId }
        val expense = account?.expenses?.find { it.id == expenseId }
        if (account == null || expense == null) {
          // The subscription or its account is gone, so show what's left.
          LaunchedEffect(Unit) { screen = if (account == null) Screen.Accounts else Screen.Account }
        } else {
          AccountDetailScreen(
              account = account.scopedTo(expense),
              updating = account.id in viewModel.updating,
              onBack = { screen = expenseFrom },
              // Actions run on the aggregator's account.
              onAction = { viewModel.run(activity, it, account) },
              onLink = { viewModel.connect(activity, account.company.id) },
              through = account.company.takeIf { it.id != expense.company?.id },
              onThrough = { screen = Screen.Account },
          )
        }
      }
    }
  }
}
