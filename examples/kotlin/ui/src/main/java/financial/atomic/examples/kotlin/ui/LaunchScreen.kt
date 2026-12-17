package financial.atomic.examples.kotlin.ui

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Product
import kotlinx.coroutines.launch

/**
 * The screen the Deposit, Switch and Manage examples share: a public token, a button that opens
 * Transact, and a log of what Transact reports. Each example's view model has its SDK code.
 *
 * @param action The label of the button that opens Transact, such as Start Deposit Switch.
 * @param code The view model whose code the **Code** button shows.
 * @param module The example's folder under `examples`, for the code's link to GitHub.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchScreen(
    product: String,
    api: String,
    description: String,
    action: String,
    log: ActivityLog,
    code: Class<*>,
    module: String,
    onOpen: (publicToken: String) -> Unit,
    onExamples: () -> Unit,
) {
  // Starts with the token pasted on the examples list.
  var token by SharedPublicToken
  // Checks tokens Create token made against what Create Access Token requires for the product.
  val kind = Product.entries.first { it.label == product }
  val check = checkToken(token, kind)
  val snackbar = remember { SnackbarHostState() }
  var sheet by remember { mutableStateOf<Sheet?>(null) }
  val clipboard = LocalClipboard.current
  val scope = rememberCoroutineScope()
  val copy: (String) -> Unit = { text ->
    scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(product, text))) }
  }

  val scroll = rememberScrollState()
  CompositionLocalProvider(LocalOnExamples provides onExamples) {
    Box(Modifier.fillMaxSize()) {
      Column(Modifier.fillMaxSize().background(Brand.Wash).imePadding().verticalScroll(scroll)) {
        HeroHeader {
          Eyebrow("Example · $api", color = Brand.VioletOnDark)
          HeroTitle(product, size = 44.sp)
          Text(description, color = Brand.GreyBlue, fontSize = 15.sp, lineHeight = 23.sp)
        }

        Column(
            Modifier.padding(24.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          BrandCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Public token",
                    modifier = Modifier.weight(1f),
                    color = Brand.Navy,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                CodeButton { sheet = Sheet.Code(highlight = null) }
              }
              OutlinedTextField(
                  value = token,
                  onValueChange = { token = it.trim() },
                  placeholder = { Text("Paste a public token") },
                  supportingText = { TokenHint(token, kind, check) },
                  isError = check is TokenCheck.Missing,
                  singleLine = true,
                  modifier =
                      Modifier.fillMaxWidth().semantics { contentDescription = "Public token" },
              )
              Button(
                  onClick = {
                    log.openedAt = System.currentTimeMillis()
                    onOpen(token)
                  },
                  enabled = token.isNotEmpty() && check !is TokenCheck.Missing,
                  modifier = Modifier.fillMaxWidth().height(48.dp),
              ) {
                Text(action, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
              }
            }
            HorizontalDivider(color = Brand.Lavender)
            CreateTokenRow(product, snackbar)
          }

          Note(
              "In sandbox, sign in as test-good with any password. On a TrueAuth sign-in, type " +
                  "test-good with no password, then wait a moment so the test flow can start.")

          ActivitySection(log, onCopy = copy, onPick = { sheet = Sheet.Event(it) })
        }
      }
      StatusBarScrim(visible = scroll.canScrollBackward)
      BrandSnackbarHost(snackbar)
    }
  }

  sheet?.let { shown ->
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Slides the sheet away before it leaves the screen.
    val close: () -> Unit = { scope.launch { state.hide() }.invokeOnCompletion { sheet = null } }
    ModalBottomSheet(
        onDismissRequest = { sheet = null },
        sheetState = state,
        containerColor = Color.White,
    ) {
      // Leaves the page in view above the sheet.
      Box(Modifier.maxHeightFraction(0.9f)) {
        when (shown) {
          is Sheet.Event ->
              EventSheet(
                  shown.event,
                  onCopy = copy,
                  onCode = { sheet = Sheet.Code(shown.event.type.callback) },
                  onClose = close,
              )
          is Sheet.Code ->
              CodeSheet(product, action, code, module, log, shown.highlight, onCopy = copy, close)
        }
      }
    }
  }
}

/** Says whether the token suits the product, when the app knows what's in it. */
@Composable
private fun TokenHint(token: String, product: Product, check: TokenCheck) {
  val label = product.label
  val needs = product.needs.joinToString(" and ") { it.what }
  when {
    token.isEmpty() -> Text("Your server creates it with Create Access Token.")
    check is TokenCheck.Missing -> {
      val names = check.fields.joinToString(" or ") { it.name }
      Text("This token has no $names, so $label can't use it.")
    }
    check is TokenCheck.Ready ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.Check, null, tint = Brand.Success, modifier = Modifier.size(16.dp))
          Text(
              if (needs.isEmpty()) "Ready for $label." else "Ready for $label. It has $needs.",
              color = Brand.Success,
          )
        }
    needs.isNotEmpty() -> Text("A $label token needs $needs.")
    else -> Text("Your server creates it with Create Access Token.")
  }
}

private sealed interface Sheet {
  class Event(val event: LogEvent) : Sheet

  /** @param highlight The callback to mark, when an event opened the sheet. */
  class Code(val highlight: String?) : Sheet
}

@Composable
private fun CodeButton(onClick: () -> Unit) {
  Row(
      modifier =
          Modifier.minimumInteractiveComponentSize()
              .heightIn(min = 36.dp)
              .clip(CircleShape)
              .background(Brand.Lavender)
              .clickable(role = Role.Button, onClickLabel = "Show the code", onClick = onClick)
              .padding(start = 10.dp, end = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(Icons.Code, null, tint = Brand.VioletDeep, modifier = Modifier.size(18.dp))
    Text("Code", color = Brand.VioletDeep, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
  }
}

private fun Modifier.maxHeightFraction(fraction: Float) = layout { measurable, constraints ->
  val max = (constraints.maxHeight * fraction).toInt()
  val placeable =
      measurable.measure(
          constraints.copy(minHeight = minOf(constraints.minHeight, max), maxHeight = max))
  layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}
