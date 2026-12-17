package financial.atomic.examples.kotlin.nativepaymentshub

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import financial.atomic.examples.kotlin.ui.Brand
import financial.atomic.examples.kotlin.ui.BrandCard
import financial.atomic.examples.kotlin.ui.CardRows
import financial.atomic.examples.kotlin.ui.HeroHeader
import financial.atomic.examples.kotlin.ui.HeroTitle
import financial.atomic.examples.kotlin.ui.Icons
import financial.atomic.examples.kotlin.ui.SectionTitle
import financial.atomic.examples.kotlin.ui.StatusBarScrim
import financial.atomic.transact.api.Account
import financial.atomic.transact.api.Company
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

/** The dashboard: what's due soon, the user's expenses, and what the app has done. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
    accounts: List<Account>,
    loaded: Boolean,
    testMerchants: List<Company>,
    events: List<Event>,
    refreshing: Boolean,
    opening: String?,
    updating: Set<String>,
    onRefresh: () -> Unit,
    onOpen: (Account) -> Unit,
    onOpenExpense: (Account, Account.Expense) -> Unit,
    onLink: (Account) -> Unit,
    onConnect: (Company) -> Unit,
    onAddExpenses: () -> Unit,
) {
  // An account that isn't connected or running an action needs the user to link it.
  val (expenses, unlinked) = accounts.partition { it.isConnected || it.processing }
  val listState = rememberLazyListState()
  // The button shows its label only while the list is scrolled to the top.
  val expanded = !listState.canScrollBackward

  PullToRefreshBox(
      isRefreshing = refreshing,
      onRefresh = onRefresh,
      modifier = Modifier.fillMaxSize().background(Brand.Wash),
  ) {
    LazyColumn(Modifier.fillMaxSize(), state = listState) {
      item { Header(accounts) }
      item {
        Column(
            // The bottom padding keeps the last card clear of the Add expenses button.
            Modifier.navigationBarsPadding()
                .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 104.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
          when {
            // Placeholders until the first read, so the empty state doesn't flash first.
            !loaded -> Section("Expenses") { LoadingRows() }
            accounts.isEmpty() ->
                Section("Expenses") { EmptyState(testMerchants, opening, onConnect) }
          }
          if (unlinked.isNotEmpty()) {
            Section("Needs attention") {
              BrandCard { CardRows(unlinked) { UnlinkedRow(it, opening, onLink) } }
            }
          }
          if (expenses.isNotEmpty()) {
            Section("Expenses") {
              BrandCard {
                CardRows(entries(expenses)) { entry ->
                  when (entry) {
                    is Entry.Single ->
                        ExpenseRow(
                            entry.account,
                            entry.account.primaryExpense,
                            entry.account.id in updating,
                        ) {
                          onOpen(entry.account)
                        }
                    is Entry.Group -> GroupHeader(entry.account, onOpen)
                    is Entry.Bill ->
                        ExpenseRow(entry.account, entry.expense, entry.account.id in updating) {
                          onOpenExpense(entry.account, entry.expense)
                        }
                  }
                }
              }
            }
          }
          if (events.isNotEmpty()) Section("Activity") { BrandCard { Activity(events) } }
        }
      }
    }
    StatusBarScrim(visible = listState.canScrollBackward)
    ExtendedFloatingActionButton(
        text = { Text("Add expenses", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) },
        icon = {
          // The icon names the button while the label is hidden.
          Icon(
              Icons.Plus,
              contentDescription = if (expanded) null else "Add expenses",
              modifier = Modifier.size(20.dp),
          )
        },
        onClick = onAddExpenses,
        modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(24.dp),
        expanded = expanded,
        shape = CircleShape,
        containerColor = Brand.Violet,
        contentColor = Color.White,
    )
  }
}

/** The title and the total due in the next 30 days. */
@Composable
private fun Header(accounts: List<Account>) {
  HeroHeader(top = { HeroTitle("Payments Hub", size = 22.sp) }) {
    // Grows in once accounts arrive, instead of pushing the page down in one frame.
    AnimatedVisibility(accounts.isNotEmpty(), enter = fadeIn() + expandVertically()) {
      val bills = upcomingBills(accounts)
      Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "Due in the next 30 days",
            color = Brand.GreyBlue,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            money(bills.sumOf { it.amount }),
            color = Color.White,
            fontSize = 44.sp,
            lineHeight = 48.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.02).em,
        )
        Text(upcomingLine(bills), color = Brand.LightGreyBlue, fontSize = 14.sp, lineHeight = 20.sp)
      }
    }
  }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle(title)
    content()
  }
}

/** A dashboard row: an account, an aggregator's header, or one of the aggregator's bills. */
private sealed interface Entry {
  class Single(val account: Account) : Entry

  class Group(val account: Account) : Entry

  class Bill(val account: Account, val expense: Account.Expense) : Entry
}

/** Like the web, an aggregator's bills get rows of their own, here under its header. */
private fun entries(accounts: List<Account>): List<Entry> =
    accounts.flatMap { account ->
      if (!account.isAggregator) listOf(Entry.Single(account))
      else listOf(Entry.Group(account)) + account.dashboardExpenses.map { Entry.Bill(account, it) }
    }

/** Names the company that bills the rows below it, and opens its page with all of them. */
@Composable
private fun GroupHeader(account: Account, onOpen: (Account) -> Unit) {
  Row(
      Modifier.fillMaxWidth()
          .clickable(enabled = account.isConnected) { onOpen(account) }
          .background(Brand.LavenderLight)
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CompanyLogo(account.company.name, account.company.branding, 24.dp)
    Text(
        "Through ${account.company.name}",
        Modifier.weight(1f),
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    Text(
        "See all ${account.expenses.size}",
        color = Brand.Muted,
        fontSize = 13.sp,
        lineHeight = 18.sp)
    Icon(
        Icons.ChevronRight,
        contentDescription = null,
        tint = Brand.DarkGreyBlue,
        modifier = Modifier.size(16.dp),
    )
  }
}

/** An account whose connection broke, or whose first sign-in didn't finish. */
@Composable
private fun UnlinkedRow(account: Account, opening: String?, onLink: (Account) -> Unit) {
  val amount = account.primaryExpense?.let { " · ${money(it.amount)}" }.orEmpty()
  AccountRow(
      account.company.name,
      account.company.branding,
      subtitle = {
        if (account.isDisconnected) Subtitle("Disconnected$amount", Brand.Danger)
        else Subtitle("Not connected$amount", Brand.Muted)
      },
  ) {
    if (opening == account.company.id) Spinner("Opening")
    else SmallButton("Link", onClick = { onLink(account) }, enabled = opening == null)
  }
}

/** The activity log as a timeline, newest first. */
@Composable
private fun Activity(events: List<Event>) {
  // Ticks so "Now" turns into minutes.
  val now by
      produceState(System.currentTimeMillis()) {
        while (true) {
          delay(30.seconds)
          value = System.currentTimeMillis()
        }
      }
  val newest = events.asReversed()
  Column(Modifier.padding(16.dp)) {
    newest.forEachIndexed { index, event ->
      val last = index == newest.lastIndex
      Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // The dot, on one line that joins the events.
        Box(
            Modifier.width(10.dp).fillMaxHeight().drawBehind {
              val dot = 10.dp.toPx()
              drawLine(
                  Brand.LightGreyBlue,
                  Offset(center.x, if (index == 0) dot else 0f),
                  Offset(center.x, if (last) dot else size.height),
                  strokeWidth = 2.dp.toPx(),
              )
            }) {
              Box(
                  Modifier.padding(top = 5.dp)
                      .size(10.dp)
                      .background(if (index == 0) Brand.Violet else Brand.GreyBlue, CircleShape))
            }
        Text(
            event.text,
            Modifier.weight(1f).padding(bottom = if (last) 0.dp else 14.dp),
            color = Brand.Navy,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Text(ago(event.time, now), color = Brand.Muted, fontSize = 12.sp, lineHeight = 20.sp)
      }
    }
  }
}

/** The dashboard before any accounts, offering Atomic's test merchants. */
@Composable
private fun EmptyState(
    testMerchants: List<Company>,
    opening: String?,
    onConnect: (Company) -> Unit
) {
  BrandCard {
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
          if (testMerchants.isEmpty()) "Start with a popular merchant"
          else "Start with Atomic's Mock Merchants",
          fontSize = 17.sp,
          fontWeight = FontWeight.Bold,
      )
      Text(
          "Link to cancel, pause, and change plans.",
          color = Brand.Muted,
          fontSize = 14.sp,
          lineHeight = 20.sp,
      )
      if (testMerchants.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        MerchantTiles(testMerchants, opening, onConnect)
      }
    }
  }
}
