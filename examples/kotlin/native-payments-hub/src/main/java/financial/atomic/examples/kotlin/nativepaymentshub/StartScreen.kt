package financial.atomic.examples.kotlin.nativepaymentshub

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import financial.atomic.examples.kotlin.ui.Brand
import financial.atomic.examples.kotlin.ui.BrandCard
import financial.atomic.examples.kotlin.ui.BrandSnackbarHost
import financial.atomic.examples.kotlin.ui.CreateTokenRow
import financial.atomic.examples.kotlin.ui.Eyebrow
import financial.atomic.examples.kotlin.ui.HeroHeader
import financial.atomic.examples.kotlin.ui.HeroTitle
import financial.atomic.examples.kotlin.ui.SharedPublicToken
import financial.atomic.examples.kotlin.ui.StatusBarScrim

/** Starts a session with a pasted public token. */
@Composable
fun StartScreen(
    events: List<Event>,
    onStart: (publicToken: String) -> Unit,
) {
  // Starts with the token pasted on the examples list.
  var token by SharedPublicToken
  val snackbar = remember { SnackbarHostState() }

  val scroll = rememberScrollState()
  Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().background(Brand.Wash).imePadding().verticalScroll(scroll)) {
      HeroHeader(top = { Eyebrow("Example · Native", color = Brand.VioletOnDark) }) {
        HeroTitle("Payments", accent = "Hub")
        Text(
            "Bills and subscriptions, in your own screens.",
            color = Brand.GreyBlue,
            fontSize = 15.sp,
            lineHeight = 23.sp,
        )
      }

      Column(
          Modifier.padding(24.dp).navigationBarsPadding(),
          verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        BrandCard {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Start a session", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = token,
                onValueChange = { token = it },
                label = { Text("Public token") },
                supportingText = { Text("Your server creates it with Create Access Token.") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onStart(token.trim()) },
                enabled = token.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
              Text("Create session", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
          }
          HorizontalDivider(color = Brand.Lavender)
          CreateTokenRow("Payments Hub", snackbar)
        }

        BrandCard {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("How it works", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Step(1, "Create a session", "TransactSession")
            Step(2, "Find a company", "searchCompanies")
            Step(3, "Connect an account", "present")
            Step(4, "Read accounts", "getAccounts")
            Step(5, "Run an action", "executeAction")
          }
        }

        // Errors, such as an expired token.
        events.forEach { event ->
          Text(event.text, color = Brand.Muted, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        }
      }
    }
    StatusBarScrim(visible = scroll.canScrollBackward)
    BrandSnackbarHost(snackbar)
  }
}

@Composable
private fun Step(number: Int, title: String, call: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
        Modifier.size(24.dp)
            .background(if (number == 1) Brand.Violet else Brand.Lavender, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
      Text(
          "$number",
          color = if (number == 1) Color.White else Brand.Navy,
          fontFamily = FontFamily.Monospace,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
      )
    }
    Text(
        title,
        modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
    )
    Text(call, color = Brand.Muted, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
  }
}
