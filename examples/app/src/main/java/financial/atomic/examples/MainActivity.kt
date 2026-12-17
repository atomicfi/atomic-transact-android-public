package financial.atomic.examples

import android.app.Activity
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import financial.atomic.examples.api.AtomicApiActivity
import financial.atomic.examples.kotlin.nativepaymentshub.MainActivity as NativePaymentsHub
import financial.atomic.examples.kotlin.session.deposit.MainActivity as SessionDeposit
import financial.atomic.examples.kotlin.session.manage.MainActivity as SessionManage
import financial.atomic.examples.kotlin.session.paymentswitch.MainActivity as SessionSwitch
import financial.atomic.examples.kotlin.ui.Brand
import financial.atomic.examples.kotlin.ui.BrandCard
import financial.atomic.examples.kotlin.ui.BrandTheme
import financial.atomic.examples.kotlin.ui.CardRows
import financial.atomic.examples.kotlin.ui.Eyebrow
import financial.atomic.examples.kotlin.ui.HeroHeader
import financial.atomic.examples.kotlin.ui.HeroTitle
import financial.atomic.examples.kotlin.ui.Icons
import financial.atomic.examples.kotlin.ui.LinkRow
import financial.atomic.examples.kotlin.ui.SharedPublicToken

/** Lists the examples. Each one is its own activity, and its Examples button comes back here. */
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Light status bar icons, over the dark header.
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT))
    setContent { BrandTheme { Examples(open = { startActivity(Intent(this, it)) }) } }
  }
}

private class Example(
    val name: String,
    val icon: ImageVector,
    val activity: Class<out Activity>,
    val description: String,
)

private val createToken =
    Example(
        "Create token",
        Icons.Key,
        AtomicApiActivity::class.java,
        "Call POST /access-token with your API keys",
    )

private val sessionExamples =
    listOf(
        Example(
            "Deposit",
            ProductIcons.Deposit,
            SessionDeposit::class.java,
            "Switch a user's direct deposit",
        ),
        Example(
            "Switch",
            Icons.Card,
            SessionSwitch::class.java,
            "Change the card a user pays a merchant with",
        ),
        Example(
            "Manage",
            ProductIcons.Manage,
            SessionManage::class.java,
            "Transact's Payments Hub, where users connect and manage their bills",
        ),
        Example(
            "Native Payments Hub",
            ProductIcons.Phone,
            NativePaymentsHub::class.java,
            "Payments Hub in your own screens",
        ),
    )

@Composable
private fun Examples(open: (Class<out Activity>) -> Unit) {
  Column(
      Modifier.fillMaxSize()
          .background(Brand.Wash)
          .imePadding()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()) {
        HeroHeader {
          Eyebrow("Transact SDK ${BuildConfig.TRANSACT_VERSION}", color = Brand.VioletOnDark)
          HeroTitle("Examples", size = 44.sp)
        }
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
          TokenCard(open)
          Section("TransactSession", "Recommended API for new integrations.", sessionExamples, open)
        }
      }
}

/** Pasted once here, the token fills in every example's token field. */
@Composable
private fun TokenCard(open: (Class<out Activity>) -> Unit) {
  var token by SharedPublicToken
  BrandCard {
    OutlinedTextField(
        value = token,
        onValueChange = { token = it.trim() },
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        label = { Text("Public token") },
        supportingText = { Text("Paste one, or create one below. Every example starts with it.") },
        trailingIcon = {
          if (token.isNotEmpty()) {
            IconButton(onClick = { token = "" }) {
              Icon(
                  Icons.Close,
                  contentDescription = "Clear the token",
                  modifier = Modifier.size(20.dp))
            }
          }
        },
        singleLine = true,
    )
    HorizontalDivider(color = Brand.Lavender)
    LinkRow(createToken.icon, createToken.name, createToken.description) {
      open(createToken.activity)
    }
  }
}

@Composable
private fun Section(
    api: String,
    caption: String,
    examples: List<Example>,
    open: (Class<out Activity>) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
          api,
          modifier = Modifier.semantics { heading() },
          color = Brand.Navy,
          fontFamily = FontFamily.Monospace,
          fontSize = 15.sp,
          lineHeight = 22.sp,
          fontWeight = FontWeight.Bold,
      )
      Text(caption, color = Brand.Muted, fontSize = 13.sp, lineHeight = 18.sp)
    }
    BrandCard {
      CardRows(examples) { LinkRow(it.icon, it.name, it.description) { open(it.activity) } }
    }
  }
}

private object ProductIcons {
  val Deposit =
      line("Deposit") {
        moveTo(3f, 10f)
        lineTo(12f, 4f)
        lineTo(21f, 10f)
        for (x in listOf(5f, 9.7f, 14.3f, 19f)) {
          moveTo(x, 10f)
          verticalLineTo(18f)
        }
        moveTo(3f, 20f)
        horizontalLineTo(21f)
      }
  val Manage =
      line("Manage") {
        moveTo(6f, 3f)
        horizontalLineTo(18f)
        verticalLineTo(21f)
        lineTo(15f, 19f)
        lineTo(12f, 21f)
        lineTo(9f, 19f)
        lineTo(6f, 21f)
        close()
        moveTo(9f, 8f)
        horizontalLineTo(15f)
        moveTo(9f, 12f)
        horizontalLineTo(15f)
      }
  val Phone =
      line("Phone") {
        moveTo(9f, 3f)
        horizontalLineTo(15f)
        arcTo(2f, 2f, 0f, false, true, 17f, 5f)
        verticalLineTo(19f)
        arcTo(2f, 2f, 0f, false, true, 15f, 21f)
        horizontalLineTo(9f)
        arcTo(2f, 2f, 0f, false, true, 7f, 19f)
        verticalLineTo(5f)
        arcTo(2f, 2f, 0f, false, true, 9f, 3f)
        close()
        moveTo(11f, 18f)
        horizontalLineTo(13f)
      }

  private fun line(name: String, block: PathBuilder.() -> Unit): ImageVector =
      ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
          .path(
              stroke = SolidColor(Color.Black),
              strokeLineWidth = 2f,
              strokeLineCap = StrokeCap.Round,
              strokeLineJoin = StrokeJoin.Round,
              pathBuilder = block,
          )
          .build()
}
