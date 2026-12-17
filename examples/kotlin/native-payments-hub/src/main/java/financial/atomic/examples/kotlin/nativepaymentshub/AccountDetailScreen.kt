package financial.atomic.examples.kotlin.nativepaymentshub

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import financial.atomic.examples.kotlin.ui.BackLink
import financial.atomic.examples.kotlin.ui.Brand
import financial.atomic.examples.kotlin.ui.BrandCard
import financial.atomic.examples.kotlin.ui.CardRows
import financial.atomic.examples.kotlin.ui.HeroHeader
import financial.atomic.examples.kotlin.ui.HeroTitle
import financial.atomic.examples.kotlin.ui.Icons
import financial.atomic.examples.kotlin.ui.Note
import financial.atomic.examples.kotlin.ui.SectionTitle
import financial.atomic.examples.kotlin.ui.StatusBarScrim
import financial.atomic.transact.api.Account
import financial.atomic.transact.api.Action
import financial.atomic.transact.api.CompanySummary
import financial.atomic.transact.api.Order
import financial.atomic.transact.api.PaymentMethod
import java.math.BigDecimal
import kotlinx.coroutines.launch

/**
 * One account, laid out as the web Payments Hub's account page: the bill, its actions, how it's
 * paid, the plan, orders and payment history. While [updating], an action just ran and its actions
 * stay off until fresh data comes back.
 *
 * An aggregator lists its subscriptions instead, each opening with [onOpenExpense]. A subscription
 * shows as an account of its own (see [scopedTo]), with [through] naming the aggregator that bills
 * it, which [onThrough] opens.
 */
@Composable
fun AccountDetailScreen(
    account: Account,
    updating: Boolean,
    onBack: () -> Unit,
    onAction: (Action) -> Unit,
    onLink: () -> Unit,
    onOpenExpense: (Account.Expense) -> Unit = {},
    through: CompanySummary? = null,
    onThrough: () -> Unit = {},
) {
  val name = account.company.name
  val expense = account.primaryExpense
  val aggregator = account.isAggregator
  // Like the web, actions wait while one runs, and need a connected account.
  val idle = !updating && !account.processing && account.isConnected
  var confirming by remember { mutableStateOf<Action?>(null) }
  val choose: (Action) -> Unit = { action ->
    if (action.type in ConfirmFirst) confirming = action else onAction(action)
  }

  val scroll = rememberScrollState()
  Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().background(Brand.Wash).verticalScroll(scroll)) {
      HeroHeader(top = { BackLink("Payments Hub", onBack) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          CompanyLogo(name, account.company.branding, 48.dp)
          Spacer(Modifier.weight(1f))
          account.disconnectAction?.let {
            MoreMenu(name, enabled = !updating && !account.processing) { choose(it) }
          }
        }
        HeroTitle(name, size = 28.sp)
        through?.let { ThroughChip(it, onThrough) }
      }

      Column(
          Modifier.padding(24.dp).navigationBarsPadding(),
          verticalArrangement = Arrangement.spacedBy(28.dp),
      ) {
        Summary(account, updating, idle, through, choose)
        // Like the web, an aggregator's payment details are on each subscription's page.
        if (!aggregator) {
          PaymentMethodCard(
              expense?.paymentMethod,
              expense?.actions?.find { it.type == "switch" },
              enabled = idle,
              paidThrough = through,
              onPaidThrough = onThrough,
          ) {
            choose(it)
          }
        }
        when {
          aggregator -> Subscriptions(account, updating, onOpenExpense)
          account.expenses.size > 1 -> Expenses(account)
          else -> Plan(account, onLink)
        }
        account.orders?.takeIf { it.isNotEmpty() }?.let { Orders(it) }
        if (!aggregator) PaymentHistory(expense?.paymentHistory.orEmpty())
      }
    }
    StatusBarScrim(visible = scroll.canScrollBackward)
  }

  confirming?.let { action ->
    ConfirmSheet(action, name, onDismiss = { confirming = null }) { onAction(action) }
  }
}

/** Pausing, cancelling and disconnecting ask first. */
private val ConfirmFirst = setOf("pause-plan", "cancel-plan", "disconnect-account")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConfirmSheet(
    action: Action,
    company: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
  val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()
  var closing by remember { mutableStateOf(false) }
  val (title, body, cta) = confirmCopy(action.type, company)
  // Slides the sheet away, then acts once.
  val close: (confirmed: Boolean) -> Unit = { confirmed ->
    closing = true
    scope
        .launch { state.hide() }
        .invokeOnCompletion {
          onDismiss()
          if (confirmed) onConfirm()
        }
  }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = Color.White) {
    Column(
        Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(title, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
      Text(body, color = Brand.Muted, fontSize = 15.sp, lineHeight = 22.sp)
      Button(
          onClick = { close(true) },
          enabled = !closing,
          modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text(cta, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
      }
      OutlinedButton(
          onClick = { close(false) },
          enabled = !closing,
          modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text("Not now", color = Brand.Navy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@Composable
private fun MoreMenu(name: String, enabled: Boolean, onDisconnect: () -> Unit) {
  var open by remember { mutableStateOf(false) }
  Box {
    IconButton(
        onClick = { open = true },
        modifier = Modifier.background(Brand.LightGreyBlue.copy(alpha = 0.14f), CircleShape),
    ) {
      Icon(Icons.MoreVertical, "More options for $name", tint = Color.White)
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
      DropdownMenuItem(
          text = { Text("Disconnect") },
          enabled = enabled,
          onClick = {
            open = false
            onDisconnect()
          },
      )
    }
  }
}

/** A pill under a subscription's name that opens the aggregator that bills it. */
@Composable
private fun ThroughChip(company: CompanySummary, onClick: () -> Unit) {
  Row(
      Modifier.clip(RoundedCornerShape(999.dp))
          .background(Brand.LightGreyBlue.copy(alpha = 0.14f))
          .clickable(onClickLabel = "Open ${company.name}", onClick = onClick)
          .padding(start = 4.dp, top = 4.dp, end = 10.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    CompanyLogo(company.name, company.branding, 22.dp)
    Text(
        "Through ${company.name}",
        color = Color.White,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
    )
    Icon(Icons.ChevronRight, null, tint = Color.White, modifier = Modifier.size(14.dp))
  }
}

/** The amount, when it's due, and the plan's actions as round buttons, on while [idle]. */
@Composable
private fun Summary(
    account: Account,
    updating: Boolean,
    idle: Boolean,
    through: CompanySummary?,
    choose: (Action) -> Unit,
) {
  val expense = account.primaryExpense
  val aggregator = account.isAggregator
  // With several bills, the web Payments Hub totals the monthly ones.
  val amount: BigDecimal?
  val per: String
  if (account.expenses.size > 1) {
    amount =
        account.expenses
            .filter { it.billingCycle.equals("monthly", ignoreCase = true) }
            .fold(BigDecimal.ZERO) { sum, it -> sum + it.amount }
    per = "month"
  } else {
    amount = expense?.amount
    per = period(expense?.billingCycle)
  }

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      when {
        updating -> StatusBadge("Refreshing", Brand.Violet, busy = true)
        account.processing -> StatusBadge("In progress", Brand.Warning)
      }
      // A subscription with nothing to pay yet shows its plan below instead of $0.00.
      if (amount != null && expense?.hasNoBill != true) {
        Row(verticalAlignment = Alignment.Bottom) {
          Text(money(amount), fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Black)
          Text(
              " / $per",
              modifier = Modifier.padding(bottom = 6.dp),
              color = Brand.Muted,
              fontSize = 17.sp,
          )
        }
      }
      Text(
          when {
            // Actions run on the whole aggregator, so they're off on all its subscriptions.
            updating && through != null ->
                "Actions are off until ${through.name} updates. That includes its other subscriptions."
            updating -> "Actions are off until the account updates."
            account.processing -> "Running an action. Actions are off until it finishes."
            aggregator -> subscriptionsLine(account)
            expense?.hasNoBill == true -> noBillLine(expense)
            else -> expense?.dueDate?.let { dueLine(it, expense.autopayStatus) } ?: "No due date"
          },
          color = Brand.LightNavy,
          fontSize = 15.sp,
          lineHeight = 22.sp,
      )
    }
    expense?.amountDisclaimer?.let { Note(it) }
    // An aggregator's plan actions are on each subscription's page.
    val actions = if (aggregator) emptyList() else account.planActions
    if (actions.isNotEmpty()) {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        actions.forEach { action ->
          RoundAction(action, account.company.name, enabled = idle && !action.disabled) {
            choose(action)
          }
        }
      }
    }
  }
}

@Composable
private fun RoundAction(action: Action, company: String, enabled: Boolean, onClick: () -> Unit) {
  val label = ActionLabels.getValue(action.type)
  Column(
      Modifier.widthIn(min = 56.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(56.dp),
        colors =
            IconButtonDefaults.filledIconButtonColors(
                containerColor = Brand.Navy,
                contentColor = Color.White,
                disabledContainerColor = Brand.Navy.copy(alpha = 0.35f),
                disabledContentColor = Color.White,
            ),
    ) {
      Icon(actionIcon(action.type), "$label for $company", Modifier.size(24.dp))
    }
    Text(label, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
  }
}

private fun actionIcon(type: String) =
    when (type) {
      "pause-plan" -> Icons.Pause
      "cancel-plan" -> Icons.Close
      else -> Icons.Pencil
    }

@Composable
private fun PaymentMethodCard(
    method: PaymentMethod?,
    switchAction: Action?,
    enabled: Boolean,
    paidThrough: CompanySummary?,
    onPaidThrough: () -> Unit,
    onSwitch: (Action) -> Unit,
) {
  BrandCard {
    Row(
        Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
          Modifier.size(width = 44.dp, height = 30.dp)
              .background(Brand.Navy, RoundedCornerShape(6.dp)),
          contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Card, null, tint = Color.White, modifier = Modifier.size(18.dp))
      }
      Column(Modifier.weight(1f)) {
        Text("Payment method", color = Brand.Muted, fontSize = 13.sp, lineHeight = 18.sp)
        Text(
            methodLabel(method), fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
        paidThrough?.let { company ->
          Text(
              buildAnnotatedString {
                append("Paid through ")
                withStyle(SpanStyle(color = Brand.Violet, fontWeight = FontWeight.Bold)) {
                  append(company.name)
                }
              },
              Modifier.clickable(onClickLabel = "Open ${company.name}", onClick = onPaidThrough),
              color = Brand.Muted,
              fontSize = 13.sp,
              lineHeight = 18.sp,
          )
        }
      }
      switchAction?.let { action ->
        OutlinedButton(
            onClick = { onSwitch(action) },
            enabled = enabled,
            modifier = Modifier.heightIn(min = 32.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand.Navy),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        ) {
          Text("Switch", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

private fun methodLabel(method: PaymentMethod?): String {
  if (method == null) return "Unavailable"
  val kind = (method.brand ?: method.type ?: "Card").replaceFirstChar { it.uppercase() }
  return method.lastFour?.let { "$kind •• $it" } ?: kind
}

@Composable
private fun Plan(account: Account, onLink: () -> Unit) {
  val plan = account.primaryExpense?.plans?.firstOrNull()
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle("Your plan")
    BrandCard {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (plan == null) {
          Text("No plan information available", color = Brand.Muted, fontSize = 14.sp)
        } else {
          Labeled("Plan", plan.description)
          plan.amount?.let { Labeled("Monthly total", money(it)) }
          plan.pendingChange?.let { change ->
            val date = change.startDate?.let { " on ${fullDate(it)}" }.orEmpty()
            Note(
                change.description?.let { "Your plan changes to $it$date." }
                    ?: "Your plan changes$date.")
          }
        }
        if (!account.isConnected) {
          Button(onClick = onLink, modifier = Modifier.fillMaxWidth()) { Text("Link account") }
        }
      }
    }
  }
}

@Composable
private fun Labeled(label: String, value: String) {
  Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(label, Modifier.weight(1f), color = Brand.Muted, fontSize = 14.sp, lineHeight = 20.sp)
    Text(value, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
  }
}

/** An account that pays for several things, such as a phone plan's lines, lists them. */
@Composable
private fun Expenses(account: Account) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle("Paid through ${account.company.name}")
    BrandCard {
      CardRows(account.expenses) { expense ->
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          val company = expense.company ?: account.company
          CompanyLogo(expense.name, company.branding, 32.dp)
          Text(expense.name, Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
          Text(
              "${money(expense.amount)}/${period(expense.billingCycle)}",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

/** An aggregator's subscriptions, each opening its own page. */
@Composable
private fun Subscriptions(
    account: Account,
    updating: Boolean,
    onOpen: (Account.Expense) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle("Subscriptions")
    BrandCard {
      CardRows(account.expenses) { expense ->
        ExpenseRow(account, expense, updating) { onOpen(expense) }
      }
    }
    Text(
        "Each subscription's page has its actions and payment history.",
        color = Brand.Muted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
  }
}

@Composable
private fun Orders(orders: List<Order>) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle("Orders")
    BrandCard {
      CardRows(orders.sortedByDescending { it.date }.take(5)) { order ->
        val count = order.products.size
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ProductStack()
          Column(Modifier.weight(1f)) {
            Text(fullDate(order.date), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                if (count == 1) "1 product" else "$count products",
                color = Brand.Muted,
                fontSize = 13.sp,
            )
          }
          Text(money(order.amount), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

/** Stands in for product photos. Load `Order.Product.imageUrl` with your image library. */
@Composable
private fun ProductStack() {
  Box(Modifier.size(36.dp)) {
    Box(
        Modifier.size(30.dp)
            .offset(3.dp, 3.dp)
            .rotate(-10f)
            .background(Brand.LightGreyBlue, RoundedCornerShape(6.dp)))
    Box(
        Modifier.size(30.dp)
            .offset(3.dp, 3.dp)
            .background(Brand.Lavender, RoundedCornerShape(6.dp)))
  }
}

@Composable
private fun PaymentHistory(payments: List<Account.PaymentHistoryItem>) {
  var showAll by rememberSaveable { mutableStateOf(false) }
  val sorted = payments.sortedByDescending { it.date }
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle("Payment history")
    if (sorted.isEmpty()) {
      Text("No payment history available", color = Brand.Muted, fontSize = 14.sp)
    } else {
      BrandCard {
        CardRows(if (showAll) sorted else sorted.take(5)) { payment ->
          Row(
              Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
                fullDate(payment.date) +
                    if (payment.isPending == true) " (Payment processing)" else "",
                Modifier.weight(1f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(money(payment.amount), fontSize = 15.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
    if (sorted.size > 5) {
      TextButton(onClick = { showAll = !showAll }) {
        Text(if (showAll) "Show less" else "View more", color = Brand.Navy)
      }
    }
  }
}

private fun confirmCopy(type: String, company: String): Triple<String, String, String> =
    when (type) {
      "pause-plan" ->
          Triple(
              "Pause $company?",
              "This pauses payments for at least 1 month. The merchant sets the actual length.",
              "Pause plan",
          )
      "cancel-plan" ->
          Triple(
              "Cancel $company?",
              "This cancels the plan right away. You may keep access until the billing cycle ends.",
              "Cancel plan",
          )
      else ->
          Triple(
              "Disconnect $company?",
              "This signs you out of the account and removes it from your expenses.",
              "Disconnect",
          )
    }
