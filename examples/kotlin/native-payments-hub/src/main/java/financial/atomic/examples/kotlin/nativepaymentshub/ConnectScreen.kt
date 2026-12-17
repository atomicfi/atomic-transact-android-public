package financial.atomic.examples.kotlin.nativepaymentshub

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import financial.atomic.examples.kotlin.ui.BackLink
import financial.atomic.examples.kotlin.ui.Brand
import financial.atomic.examples.kotlin.ui.BrandCard
import financial.atomic.examples.kotlin.ui.CardRows
import financial.atomic.examples.kotlin.ui.Eyebrow
import financial.atomic.examples.kotlin.ui.HeroHeader
import financial.atomic.examples.kotlin.ui.HeroTitle
import financial.atomic.examples.kotlin.ui.Icons
import financial.atomic.transact.api.Account
import financial.atomic.transact.api.Company
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

private const val TestMerchantsDocs =
    "https://docs.atomicfi.com/paylink/guides/test-merchants#available-test-merchants"

/** Finds a merchant to connect: Atomic's test merchants, or search results as you type. */
@Composable
fun ConnectScreen(
    testMerchants: List<Company>,
    searchResults: SearchResults?,
    accounts: List<Account>,
    opening: String?,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onConnect: (Company) -> Unit,
) {
  var query by rememberSaveable { mutableStateOf("") }

  // Searches once typing pauses.
  LaunchedEffect(query) {
    if (query.isNotBlank()) {
      delay(300.milliseconds)
      onSearch(query.trim())
    }
  }

  Column(Modifier.fillMaxSize().background(Brand.Wash).imePadding()) {
    HeroHeader(top = { BackLink("Payments Hub", onBack) }) {
      HeroTitle("Who do you pay?", size = 32.sp)
    }

    LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      item {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search merchants") },
            leadingIcon = { Icon(Icons.Search, contentDescription = null, Modifier.size(20.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
      }

      if (query.isNotBlank()) {
        // Only results for the text in the field now.
        val found = searchResults?.takeIf { it.query == query.trim() }
        val companies = found?.companies
        item {
          if (!companies.isNullOrEmpty()) {
            BrandCard { CardRows(companies) { ResultRow(it, opening, onConnect) } }
          } else {
            val note =
                when {
                  found == null -> "Searching…"
                  companies == null -> "Couldn't search merchants."
                  else -> "No merchants match “${query.trim()}”."
                }
            Text(note, color = Brand.Muted, fontSize = 14.sp)
          }
        }
      } else if (testMerchants.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow("Test merchants")
            MerchantTiles(testMerchants, opening, onConnect)
          }
        }
      }

      item { TestCredentials() }
      if (accounts.isEmpty()) item { Spacer(Modifier.navigationBarsPadding()) }
    }

    if (accounts.isNotEmpty()) YourMerchants(accounts)
  }
}

@Composable
private fun ResultRow(company: Company, opening: String?, onConnect: (Company) -> Unit) {
  Row(
      modifier =
          Modifier.fillMaxWidth()
              .clickable(enabled = opening == null) { onConnect(company) }
              .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    CompanyLogo(company.name, company.branding, 40.dp)
    Text(company.name, Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.Bold)
    if (opening == company.id) Spinner("Opening")
    else Icon(Icons.ChevronRight, null, tint = Brand.DarkGreyBlue, modifier = Modifier.size(20.dp))
  }
}

/** Which test merchant to pick and what to sign in as. Open until the user closes it. */
@Composable
private fun TestCredentials() {
  var open by rememberSaveable { mutableStateOf(true) }
  Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      color = Brand.LavenderLight,
      border = BorderStroke(1.dp, Brand.LightGreyBlue),
  ) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
      Row(
          modifier =
              Modifier.fillMaxWidth()
                  .clickable(role = Role.Button) { open = !open }
                  .semantics { stateDescription = if (open) "Expanded" else "Collapsed" },
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
            "Test merchants and credentials",
            Modifier.weight(1f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
        Icon(
            Icons.ChevronRight,
            contentDescription = null,
            tint = Brand.Navy,
            modifier = Modifier.size(20.dp).rotate(if (open) 90f else 0f),
        )
      }
      if (open) {
        Column(
            Modifier.padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Paragraph(
              buildAnnotatedString {
                bold("Mocky Subscription")
                append(" (one monthly plan), ")
                bold("Mocky Aggregator")
                append(" (subscriptions billed through an app store) or ")
                bold("Mocky Shopping")
                append(" (orders plus a subscription).")
              })
          Paragraph(
              buildAnnotatedString {
                append("Sign in as ")
                code("test-good")
                append(" with any password. Other usernames set a starting state: ")
                code("test-pending-cancel")
                append(", ")
                code("test-cancelled")
                append(", ")
                code("test-pending-pause")
                append(", ")
                code("test-paused")
                append(", or a failure such as ")
                code("test-action-failed")
                append(".")
              })
          Paragraph(
              buildAnnotatedString {
                append("On a real merchant that uses TrueAuth, type ")
                code("test-good")
                append(
                    " with no password and wait a moment. It runs as Mocky Subscription under " +
                        "that merchant's name.")
              })
          Paragraph(
              buildAnnotatedString {
                withLink(
                    LinkAnnotation.Url(
                        TestMerchantsDocs,
                        TextLinkStyles(
                            SpanStyle(color = Brand.Violet, fontWeight = FontWeight.SemiBold)),
                    )) {
                      append("All test merchants and credentials")
                    }
              })
        }
      }
    }
  }
}

@Composable
private fun Paragraph(text: AnnotatedString) {
  Text(text, color = Brand.Navy, fontSize = 14.sp, lineHeight = 20.sp)
}

private fun AnnotatedString.Builder.bold(text: String) =
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(text) }

private fun AnnotatedString.Builder.code(text: String) =
    withStyle(SpanStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp)) { append(text) }

/** The accounts the user has connected, as the web Payments Hub's drawer shows them. */
@Composable
private fun YourMerchants(accounts: List<Account>) {
  Surface(
      shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
      color = Color.White,
      shadowElevation = 12.dp,
  ) {
    Column(
        Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
          Modifier.align(Alignment.CenterHorizontally)
              .size(width = 36.dp, height = 4.dp)
              .background(Brand.LightGreyBlue, RoundedCornerShape(999.dp)))
      Text("Your merchants", fontSize = 15.sp, fontWeight = FontWeight.Bold)
      Column(
          Modifier.heightIn(max = 160.dp).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        accounts.forEach { account ->
          Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CompanyLogo(account.company.name, account.company.branding, 40.dp)
            Text(
                account.company.name,
                Modifier.weight(1f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            when {
              account.processing -> StatusBadge("In progress", Brand.Warning)
              account.isConnected -> StatusBadge("Connected", Brand.Success)
              account.isDisconnected -> StatusBadge("Disconnected", Brand.Danger)
              else -> StatusBadge("Not connected", Brand.Muted)
            }
          }
        }
      }
    }
  }
}
