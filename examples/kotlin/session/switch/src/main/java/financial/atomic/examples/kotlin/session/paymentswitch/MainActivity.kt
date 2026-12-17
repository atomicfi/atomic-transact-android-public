package financial.atomic.examples.kotlin.session.paymentswitch

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import financial.atomic.examples.kotlin.ui.BrandTheme
import financial.atomic.examples.kotlin.ui.LaunchScreen

class MainActivity : ComponentActivity() {
  private val viewModel: SwitchViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Light status bar icons, over the dark header.
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
    setContent {
      BrandTheme {
        LaunchScreen(
            product = "Switch",
            api = "TransactSession",
            description = "Changes the card a user pays a merchant with.",
            action = "Start Payment Switch",
            log = viewModel.log,
            code = SwitchViewModel::class.java,
            module = "kotlin/session/switch",
            onOpen = { token -> viewModel.open(this, token) },
            // Goes back to the examples app's list.
            onExamples = ::finish,
        )
      }
    }
  }
}
