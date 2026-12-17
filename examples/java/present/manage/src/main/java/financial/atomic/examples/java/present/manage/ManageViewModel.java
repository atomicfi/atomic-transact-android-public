package financial.atomic.examples.java.present.manage;

import android.app.Activity;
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
 * Opens Transact's Payments Hub with {@link Transact#present}. There a user connects accounts,
 * reviews their bills and subscriptions, and acts on them. Logs the events its {@link
 * TransactBroadcastReceiver} gets.
 *
 * <p>Guide: https://docs.atomicfi.com/products/manage/payments-hub
 */
public class ManageViewModel extends ViewModel {
  private final List<String> received = new ArrayList<>();
  private final MutableLiveData<List<String>> events = new MutableLiveData<>(new ArrayList<>());

  public LiveData<List<String>> getEvents() {
    return events;
  }

  /**
   * @param publicToken Created by your server with your API key and secret. Never ship those in an
   *     app. https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token
   */
  public void open(Activity activity, String publicToken) {
    // Transact picks sandbox or production from the token.
    // A manage task opens the Payments Hub. The task builder's apps() picks the Hub's sections.
    // Parameters: https://docs.atomicfi.com/paylink/reference/transact-sdk#parameters
    List<Config.Task> tasks =
        Collections.singletonList(Config.Task.builder().product(Config.Product.MANAGE).build());
    Config config = Config.builder(publicToken, Config.Scope.PAY_LINK, tasks).build();
    // A receiver passed to present() gets only this presentation's events.
    Transact.present(activity, config, receiver());
  }

  // Events arrive on the main thread. Tasks can keep reporting after onFinish or onClose.
  // https://docs.atomicfi.com/paylink/reference/transact-sdk#event-listeners
  private TransactBroadcastReceiver receiver() {
    return new TransactBroadcastReceiver() {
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

  private void log(String event) {
    received.add(event);
    events.setValue(new ArrayList<>(received));
  }
}
