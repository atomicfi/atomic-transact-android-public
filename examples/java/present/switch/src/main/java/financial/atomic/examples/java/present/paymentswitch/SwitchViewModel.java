package financial.atomic.examples.java.present.paymentswitch;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import financial.atomic.transact.Config;
import financial.atomic.transact.Transact;
import financial.atomic.transact.receiver.TransactBroadcastReceiver;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Opens Transact with {@link Transact#present} to switch the card a user pays a merchant with, and
 * logs the events its {@link TransactBroadcastReceiver} gets.
 *
 * <p>Guide: https://docs.atomicfi.com/products/switch/implementation
 */
public class SwitchViewModel extends ViewModel {
  private final List<String> received = new ArrayList<>();
  private final MutableLiveData<List<String>> events = new MutableLiveData<>(new ArrayList<>());

  public LiveData<List<String>> getEvents() {
    return events;
  }

  /**
   * @param publicToken Created by your server with your API key and secret. Never ship those in an
   *     app. A Switch token needs the user's identity.
   *     https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token
   */
  public void open(Activity activity, String publicToken) {
    // Transact picks sandbox or production from the token.
    // Switch is a PayLink product, so it needs the pay-link scope.
    // Parameters: https://docs.atomicfi.com/paylink/reference/transact-sdk#parameters
    List<Config.Task> tasks =
        Collections.singletonList(Config.Task.builder().product(Config.Product.SWITCH).build());
    Config config = Config.builder(publicToken, Config.Scope.PAY_LINK, tasks).build();
    // A receiver passed to present() gets only this presentation's events.
    Transact.present(activity, config, receiver(activity.getApplicationContext()));
  }

  // Events arrive on the main thread. Tasks can keep reporting after onFinish or onClose.
  // https://docs.atomicfi.com/paylink/reference/transact-sdk#event-listeners
  private TransactBroadcastReceiver receiver(Context context) {
    return new TransactBroadcastReceiver() {
      // Transact asks for the card to switch to. Don't answer if your server sends the card
      // through Atomic's API instead. https://docs.atomicfi.com/paylink/guides/jit-flow
      @Override
      public void onDataRequest(
          @NonNull List<String> fields,
          @NonNull String taskId,
          @NonNull String userId,
          @NonNull String identifier) {
        log("Transact asked for: " + TextUtils.join(", ", fields));
        // present() set the instance ID, so the card goes only to this presentation.
        String instanceId = getInstanceId();
        if (instanceId != null) {
          Transact.sendData(context, instanceId, sandboxCard());
        }
      }

      @Override
      public void onTaskStatusUpdate(@NonNull Config.TaskStatusUpdate taskData) {
        String status = taskData.getStatus().name().toLowerCase(Locale.ROOT);
        log(taskData.getCompany().getName() + ": " + status);
      }

      @Override
      public void onFinish(@NonNull String taskId) {
        log("Finished task " + taskId);
      }

      @Override
      public void onClose(@NonNull String reason) {
        log("Closed: " + reason);
      }
    };
  }

  // A sandbox test card. Sandbox accepts only Basis Theory's test cards:
  // https://docs.atomicfi.com/paylink/reference/transact-sdk#testing
  // In your app, get the user's card from your server instead.
  private static Config.TransactDataResponse sandboxCard() {
    return new Config.TransactDataResponse(
        new Config.TransactDataResponse.CardData("5100000000000008", "12/30", "234"));
  }

  private void log(String event) {
    received.add(event);
    events.setValue(new ArrayList<>(received));
  }
}
