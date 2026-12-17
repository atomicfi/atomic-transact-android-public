package financial.atomic.examples.kotlin.present.paymentswitch

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import financial.atomic.transact.Config
import financial.atomic.transact.Transact
import financial.atomic.transact.receiver.TransactBroadcastReceiver

/**
 * Opens Transact with [Transact.present] to switch the card a user pays a merchant with, and logs
 * the events its [TransactBroadcastReceiver] gets.
 *
 * Guide: https://docs.atomicfi.com/products/switch/implementation
 */
class SwitchViewModel : ViewModel() {
  val events = mutableStateListOf<String>()

  /**
   * @param publicToken Created by your server with your API key and secret. Never ship those in an
   *   app. A Switch token needs the user's identity.
   *   https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token
   */
  fun open(activity: Activity, publicToken: String) {
    // Transact picks sandbox or production from the token.
    // Switch is a PayLink product, so it needs the pay-link scope.
    // Parameters: https://docs.atomicfi.com/paylink/reference/transact-sdk#parameters
    val config =
        Config(
            publicToken = publicToken,
            scope = Config.Scope.PAY_LINK,
            tasks = listOf(Config.Task(product = Config.Product.SWITCH)),
        )
    // A receiver passed to present() gets only this presentation's events.
    Transact.present(activity, config, receiver(activity.applicationContext))
  }

  // Events arrive on the main thread. Tasks can keep reporting after onFinish or onClose.
  // https://docs.atomicfi.com/paylink/reference/transact-sdk#event-listeners
  private fun receiver(context: Context) =
      object : TransactBroadcastReceiver() {
        // Transact asks for the card to switch to. Don't answer if your server sends the card
        // through Atomic's API instead. https://docs.atomicfi.com/paylink/guides/jit-flow
        override fun onDataRequest(
            fields: List<String>,
            taskId: String,
            userId: String,
            identifier: String,
        ) {
          events += "Transact asked for: ${fields.joinToString()}"
          // present() set instanceId, so the card goes only to this presentation.
          instanceId?.let { Transact.sendData(context, it, sandboxCard()) }
        }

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

  // A sandbox test card. Sandbox accepts only Basis Theory's test cards:
  // https://docs.atomicfi.com/paylink/reference/transact-sdk#testing
  // In your app, get the user's card from your server instead.
  private fun sandboxCard() =
      Config.TransactDataResponse(
          card =
              Config.TransactDataResponse.CardData(
                  number = "5100000000000008", expiry = "12/30", cvv = "234"))
}
