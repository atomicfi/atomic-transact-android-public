package financial.atomic.examples.kotlin.session.manage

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
  private val viewModel: ManageViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Light status bar icons, over the dark header.
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
    setContent {
      BrandTheme {
        LaunchScreen(
            product = "Manage",
            api = "TransactSession",
            description = "Transact's Payments Hub, where users connect and manage their bills.",
            action = "Open Payments Hub",
            log = viewModel.log,
            code = ManageViewModel::class.java,
            module = "kotlin/session/manage",
            onOpen = { token -> viewModel.open(this, token) },
            // Goes back to the examples app's list.
            onExamples = ::finish,
        )
      }
    }
  }
}
