package financial.atomic.examples.kotlin.session.deposit

import android.app.Activity
import androidx.lifecycle.ViewModel
import financial.atomic.examples.kotlin.ui.ActivityLog
import financial.atomic.examples.kotlin.ui.EventType
import financial.atomic.transact.Config
import financial.atomic.transact.TransactResponse
import financial.atomic.transact.TransactSession

/**
 * Opens Transact with a [TransactSession] to switch a user's direct deposit, and logs what Transact
 * reports.
 *
 * Guide: https://docs.atomicfi.com/products/deposit/implementation
 */
class DepositViewModel : ViewModel() {
  /** What the Activity section shows. */
  val log = ActivityLog()

  /**
   * @param publicToken Created by your server with your API key and secret. Never ship those in an
   *   app. https://docs.atomicfi.com/reference/api#access-token__create-access-token
   */
  fun open(activity: Activity, publicToken: String) {
    // The SDK picks sandbox or production from the token.
    val session = TransactSession(publicToken)

    // Callbacks run on the main thread. Tasks can keep reporting after onCompletion.
    // https://docs.atomicfi.com/reference/transact-sdk#event-listeners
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

    // Deposit is a UserLink product, so it needs the user-link scope.
    session.present(
        activity, Config.Scope.USER_LINK, listOf(Config.Task(product = Config.Product.DEPOSIT)))
  }
}
