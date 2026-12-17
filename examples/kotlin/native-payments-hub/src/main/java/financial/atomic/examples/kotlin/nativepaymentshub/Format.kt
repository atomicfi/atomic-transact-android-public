package financial.atomic.examples.kotlin.nativepaymentshub

import financial.atomic.transact.api.Account
import financial.atomic.transact.api.Action
import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

// Text the screens show, worded as the web Payments Hub words it.

fun money(amount: BigDecimal): String = NumberFormat.getCurrencyInstance(Locale.US).format(amount)

fun monthDay(date: Date): String = SimpleDateFormat("MMM d", Locale.US).format(date)

fun fullDate(date: Date): String = SimpleDateFormat("MMM d, yyyy", Locale.US).format(date)

/** "month" for a monthly bill, "year" for an annual one. */
fun period(billingCycle: String?): String =
    when (billingCycle?.lowercase()) {
      null,
      "monthly" -> "month"
      "annually" -> "year"
      else -> billingCycle
    }

/** "Due in 5 days", for an account row. */
fun dueSoon(date: Date): String = "Due ${relativeDay(date)}"

/** A connected account's bill that's due in the next 30 days. */
class UpcomingBill(val payee: String, val amount: BigDecimal, val dueDate: Date)

/** The bills of connected accounts due in the next 30 days, soonest first. */
fun upcomingBills(accounts: List<Account>): List<UpcomingBill> =
    accounts
        .filter { it.isConnected }
        .flatMap { account ->
          account.expenses.mapNotNull { expense ->
            val due = expense.dueDate?.takeIf { daysFromToday(it) in 0..30 }
            due?.let {
              UpcomingBill(expense.company?.name ?: account.company.name, expense.amount, it)
            }
          }
        }
        .sortedBy { it.dueDate }

/** "2 bills. Mocky Subscription is next, on Dec 12." */
fun upcomingLine(bills: List<UpcomingBill>): String {
  val next = bills.firstOrNull() ?: return "Nothing is due."
  val count = if (bills.size == 1) "1 bill" else "${bills.size} bills"
  return "$count. ${next.payee} is next, on ${monthDay(next.dueDate)}."
}

/** "Now", "4 min" or "2 hr", for the activity log. */
fun ago(time: Long, now: Long): String {
  val minutes = (now - time) / 60_000
  return when {
    minutes < 1 -> "Now"
    minutes < 60 -> "$minutes min"
    else -> "${minutes / 60} hr"
  }
}

/** "Auto-pays in 5 days on Dec 12", for the account screen. */
fun dueLine(date: Date, autopayStatus: String?): String {
  val past = daysFromToday(date) < 0
  val autopay = autopayStatus == "enabled"
  val verb =
      when {
        // Past due dates don't say whether autopay worked.
        past -> "Was due"
        autopay -> "Auto-pays"
        else -> "Due"
      }
  return "$verb ${relativeDay(date)} on ${monthDay(date)}"
}

private fun relativeDay(date: Date): String {
  val days = daysFromToday(date)
  val months = (days / 30.0).roundToInt()
  return when {
    days == 0 -> "today"
    days == 1 -> "tomorrow"
    days == -1 -> "yesterday"
    abs(days) < 26 -> if (days > 0) "in $days days" else "${-days} days ago"
    months == 1 -> "next month"
    months == -1 -> "last month"
    else -> if (months > 0) "in $months months" else "${-months} months ago"
  }
}

private fun daysFromToday(date: Date): Int {
  fun startOfDay(millis: Long) =
      Calendar.getInstance()
          .apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
          }
          .timeInMillis
  val days = (startOfDay(date.time) - startOfDay(System.currentTimeMillis())) / 86_400_000.0
  return days.roundToInt()
}

/** "4 subscriptions. Mocky Music is next, on Dec 28.", for an aggregator's page. */
fun subscriptionsLine(account: Account): String {
  val size = account.expenses.size
  val count = if (size == 1) "1 subscription" else "$size subscriptions"
  val next =
      account.expenses
          .mapNotNull { expense -> expense.dueDate?.takeIf { daysFromToday(it) >= 0 }?.to(expense) }
          .minByOrNull { it.first } ?: return "$count. Nothing is due."
  return "$count. ${next.second.company?.name ?: next.second.name} is next, on ${monthDay(next.first)}."
}

/** "Basic plan. No bill due.", for an expense with no amount or due date. */
fun noBillLine(expense: Account.Expense): String =
    expense.plans?.firstOrNull()?.description?.let { "$it plan. No bill due." } ?: "No bill due."

/** An expense with nothing to pay yet, which shows its plan instead of $0.00. */
val Account.Expense.hasNoBill: Boolean
  get() = amount.signum() == 0 && dueDate == null

val Account.Expense.isPaused: Boolean
  get() = plans?.firstOrNull()?.status == "paused"

/**
 * Bills this account pays for other companies, such as channels billed through an app store. The
 * web Payments Hub calls them sub-subscriptions, and shows each one as an account of its own.
 */
val Account.subscriptions: List<Account.Expense>
  get() = expenses.filter { it.company != null && it.company?.id != company.id }

/** An account that bills for other companies. Its page lists them instead of one bill. */
val Account.isAggregator: Boolean
  get() = subscriptions.isNotEmpty()

/** An aggregator's bills that the dashboard lists: like the web, only ones due within a year. */
val Account.dashboardExpenses: List<Account.Expense>
  get() =
      expenses.filter { expense -> expense.dueDate?.let { abs(daysFromToday(it)) < 365 } == true }

/**
 * [expense] as an account of its own, as the web Payments Hub shows a sub-subscription. Account
 * actions such as disconnect stay on the aggregator's page.
 */
fun Account.scopedTo(expense: Account.Expense): Account =
    copy(company = expense.company ?: company, expenses = listOf(expense), actions = emptyList())

/** The bill an account's summary describes: its own, or its only one. */
val Account.primaryExpense: Account.Expense?
  get() =
      expenses.firstOrNull { it.company == null || it.company?.id == company.id }
          ?: expenses.singleOrNull()

/**
 * True once a sign-in finishes. An account is `initial` before that, such as when the user closed
 * Transact during sign-in, and `disconnected` when a connection it had stops working.
 */
val Account.isConnected: Boolean
  get() = connectionStatus == "connected"

val Account.isDisconnected: Boolean
  get() = connectionStatus == "disconnected"

/** The actions the account screen offers as buttons, in the web Payments Hub's order. */
val Account.planActions: List<Action>
  get() =
      (expenses.firstOrNull()?.actions ?: actions)
          .filter { it.type in ActionLabels }
          .sortedBy { ActionLabels.keys.indexOf(it.type) }

/** The plan actions the account page shows as round buttons, in order. */
val ActionLabels =
    mapOf(
        "pause-plan" to "Pause",
        "cancel-plan" to "Cancel",
        "change-plan" to "Change plan",
    )

/** The account's disconnect action, which the account screen's menu offers. */
val Account.disconnectAction: Action?
  get() =
      actions.find { it.type == "disconnect-account" }
          ?: expenses.flatMap { it.actions }.find { it.type == "disconnect-account" }
