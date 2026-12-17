package financial.atomic.examples.kotlin.session.paymentswitch

import android.app.Activity
import androidx.lifecycle.ViewModel
import financial.atomic.examples.kotlin.ui.ActivityLog
import financial.atomic.examples.kotlin.ui.EventType
import financial.atomic.transact.Config
import financial.atomic.transact.TransactDataRequest
import financial.atomic.transact.TransactResponse
import financial.atomic.transact.TransactSession

/**
 * Opens Transact with a [TransactSession] to switch the card a user pays a merchant with, and logs
 * what Transact reports.
 *
 * Guide: https://docs.atomicfi.com/products/switch/implementation
 */
class SwitchViewModel : ViewModel() {
  /** What the Activity section shows. */
  val log = ActivityLog()

  /**
   * @param publicToken Created by your server with your API key and secret. Never ship those in an
   *   app. A Switch token needs the user's identity.
   *   https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token
   */
  fun open(activity: Activity, publicToken: String) {
    // The SDK picks sandbox or production from the token.
    val session = TransactSession(publicToken)

    // Transact asks for the card to switch to. Return null to send nothing, for example when
    // your server sends the card through Atomic's API instead.
    // https://docs.atomicfi.com/paylink/guides/jit-flow
    session.onDataRequest = { request -> cardFor(request) }

    // Callbacks run on the main thread. Tasks can keep reporting after onCompletion.
    // https://docs.atomicfi.com/paylink/reference/transact-sdk#event-listeners
    session.onLaunch = { log.add(EventType.LAUNCH, "Transact launched") }
    session.onInteraction = { interaction ->
      log.add(EventType.INTERACTION, interaction.name, data = interaction.data)
    }
    session.onAuthStatusUpdate = { update ->
      log.add(EventType.AUTH, "Signed in to ${update.company.name}", data = update)
    }
    session.onTaskStatusUpdate = { update ->
      log.add(
          EventType.TASK,
          "${update.company.name}: ${update.status.name.lowercase()}",
          "Task ${update.taskId}",
          update)
    }
    session.onCompletion = { response ->
      when (response) {
        is TransactResponse.Finished ->
            log.add(EventType.FINISH, "Finished", "Task ${response.taskId}", response.data)
        is TransactResponse.Closed ->
            log.add(EventType.CLOSE, "Closed: ${response.reason}", data = response.data)
        is TransactResponse.Error ->
            log.add(EventType.ERROR, "Couldn't open: ${response.errorCode}", data = response.data)
      }
    }
    session.onCleanup = { log.add(EventType.CLEANUP, "Transact released the session") }

    // Switch is a PayLink product, so it needs the pay-link scope.
    session.present(
        activity, Config.Scope.PAY_LINK, listOf(Config.Task(product = Config.Product.SWITCH)))
  }

  private suspend fun cardFor(request: TransactDataRequest): Config.TransactDataResponse {
    log.add(EventType.DATA, "Asked for ${request.fields.joinToString()}", data = request.data)
    // A sandbox test card. Sandbox accepts only Basis Theory's test cards:
    // https://docs.atomicfi.com/paylink/reference/transact-sdk#testing
    // In your app, get the user's card from your server here.
    return Config.TransactDataResponse(
        card =
            Config.TransactDataResponse.CardData(
                number = "5100000000000008", expiry = "12/30", cvv = "234"))
  }
}
