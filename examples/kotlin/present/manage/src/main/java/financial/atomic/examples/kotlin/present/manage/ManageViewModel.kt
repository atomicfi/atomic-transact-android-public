package financial.atomic.examples.kotlin.present.manage

import android.app.Activity
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import financial.atomic.transact.Config
import financial.atomic.transact.Transact
import financial.atomic.transact.receiver.TransactBroadcastReceiver

/**
 * Opens Transact's Payments Hub with [Transact.present]. There a user connects accounts, reviews
 * their bills and subscriptions, and acts on them. Logs the events its [TransactBroadcastReceiver]
 * gets.
 *
 * Guide: https://docs.atomicfi.com/products/manage/payments-hub
 */
class ManageViewModel : ViewModel() {
  val events = mutableStateListOf<String>()

  /**
   * @param publicToken Created by your server with your API key and secret. Never ship those in an
   *   app. https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token
   */
  fun open(activity: Activity, publicToken: String) {
    // Transact picks sandbox or production from the token.
    // A manage task opens the Payments Hub. Its `apps` picks the Hub's sections.
    // Parameters: https://docs.atomicfi.com/paylink/reference/transact-sdk#parameters
    val config =
        Config(
            publicToken = publicToken,
            scope = Config.Scope.PAY_LINK,
            tasks = listOf(Config.Task(product = Config.Product.MANAGE)),
        )
    // A receiver passed to present() gets only this presentation's events.
    Transact.present(activity, config, receiver())
  }

  // Events arrive on the main thread. Tasks can keep reporting after onFinish or onClose.
  // https://docs.atomicfi.com/paylink/reference/transact-sdk#event-listeners
  private fun receiver() =
      object : TransactBroadcastReceiver() {
        override fun onTaskStatusUpdate(taskData: Config.TaskStatusUpdate) {
          events += "${taskData.company.name}: ${taskData.status.name.lowercase()}"
        }

        override fun onFinish(taskId: String) {
          events += "Finished task $taskId"
        }

        override fun onClose(reason: String) {
          events += "Closed: $reason"
        }
      }
}
