package financial.atomic.examples.api

import android.content.ClipData
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import financial.atomic.examples.kotlin.ui.ApiKeys
import financial.atomic.examples.kotlin.ui.Brand
import financial.atomic.examples.kotlin.ui.BrandCard
import financial.atomic.examples.kotlin.ui.BrandTheme
import financial.atomic.examples.kotlin.ui.CardRows
import financial.atomic.examples.kotlin.ui.CreateAccessToken
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Field
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Product
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Response
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Server
import financial.atomic.examples.kotlin.ui.Eyebrow
import financial.atomic.examples.kotlin.ui.HeaderButton
import financial.atomic.examples.kotlin.ui.HeroHeader
import financial.atomic.examples.kotlin.ui.HeroTitle
import financial.atomic.examples.kotlin.ui.Icons
import financial.atomic.examples.kotlin.ui.KeyFields
import financial.atomic.examples.kotlin.ui.LocalOnExamples
import financial.atomic.examples.kotlin.ui.Note
import financial.atomic.examples.kotlin.ui.PillTabs
import financial.atomic.examples.kotlin.ui.SectionTitle
import financial.atomic.examples.kotlin.ui.ServerChoice
import financial.atomic.examples.kotlin.ui.SheetClose
import financial.atomic.examples.kotlin.ui.StatusBarScrim
import financial.atomic.examples.kotlin.ui.TokenRequest
import financial.atomic.examples.kotlin.ui.useToken
import kotlinx.coroutines.launch

/**
 * Try Create Access Token with your keys, like an API reference you can run, then use the token in
 * every example. In your app, your server makes this call.
 */
class AtomicApiActivity : ComponentActivity() {
  private val viewModel: AccessTokenViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // The example that opened this page, when one did. It picks its own product.
    val from = intent.getStringExtra("product")
    if (savedInstanceState == null) {
      val last = CreateAccessToken.last
      if (intent.getBooleanExtra("response", false) && last != null) {
        viewModel.show(last)
      } else {
        Product.entries.find { it.label == from }?.let(viewModel::choose)
      }
    }
    // Light status bar icons, over the dark header.
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT))
    setContent {
      BrandTheme {
        // From the examples list, the Examples button goes back to it. From an example, a back
        // button names it instead.
        val onExamples: (() -> Unit)? = if (from == null) ::finish else null
        CompositionLocalProvider(LocalOnExamples provides onExamples) {
          CreateAccessTokenScreen(
              viewModel,
              from,
              onBack = ::finish,
              onUseToken = {
                useToken(it, viewModel.sent)
                finish()
              },
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateAccessTokenScreen(
    viewModel: AccessTokenViewModel,
    from: String?,
    onBack: () -> Unit,
    onUseToken: (String) -> Unit,
) {
  val scroll = rememberScrollState()
  var curl by remember { mutableStateOf(false) }
  // Scrolls to the response when it arrives.
  val response = remember { BringIntoViewRequester() }
  LaunchedEffect(viewModel.response) { if (viewModel.response != null) response.bringIntoView() }

  // Names the example that opened the page.
  val back: (@Composable RowScope.() -> Unit)? =
      from?.let { name -> { HeaderButton(Icons.ChevronLeft, name, onBack) } }

  Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().background(Brand.Wash).imePadding().verticalScroll(scroll)) {
      HeroHeader(top = back) {
        Eyebrow("Atomic API", color = Brand.VioletOnDark)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
              "POST",
              modifier =
                  Modifier.background(Brand.Violet, RoundedCornerShape(6.dp))
                      .padding(horizontal = 8.dp, vertical = 2.dp),
              color = Color.White,
              fontFamily = FontFamily.Monospace,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
          )
          Text(
              CreateAccessToken.PATH,
              color = Brand.GreyBlue,
              fontFamily = FontFamily.Monospace,
              fontSize = 15.sp,
          )
        }
        HeroTitle("Create Access Token", size = 32.sp)
        Text(
            "The call your server makes to get the public token Transact starts with.",
            color = Brand.GreyBlue,
            fontSize = 15.sp,
            lineHeight = 23.sp,
        )
      }

      Column(
          // Leaves room for the buttons pinned at the bottom.
          Modifier.navigationBarsPadding()
              .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 108.dp),
          verticalArrangement = Arrangement.spacedBy(28.dp),
      ) {
        Group("Product", "Fills in a body that works in sandbox.") {
          Products(viewModel.product, viewModel::choose)
        }

        Group("Server and keys", "From Credentials in the Atomic Console.") {
          BrandCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              ServerChoice(showUrl = true)
              KeyFields()
            }
          }
          Note("Try it with sandbox keys. Never put your keys in your own app.")
        }

        Group(
            "Body",
            required(viewModel.product),
            right = {
              PillTabs(
                  listOf("Form", "JSON"), if (viewModel.json) 1 else 0, Modifier.width(140.dp)) {
                    viewModel.json = it == 1
                  }
            },
        ) {
          if (viewModel.json) {
            BrandCard {
              OutlinedTextField(
                  value = viewModel.body,
                  onValueChange = { viewModel.body = it },
                  textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                  keyboardOptions =
                      KeyboardOptions(
                          keyboardType = KeyboardType.Ascii, autoCorrectEnabled = false),
                  modifier = Modifier.fillMaxWidth().padding(16.dp),
              )
            }
            BrandCard {
              Eyebrow("Fields", modifier = Modifier.padding(start = 16.dp, top = 14.dp))
              CardRows(viewModel.product.fields) { FieldRow(it) }
            }
          } else {
            BodyForm(viewModel.product, viewModel.body) { viewModel.body = it }
          }
        }

        viewModel.response?.let {
          Group("Response", modifier = Modifier.bringIntoViewRequester(response)) {
            ResponseView(it, viewModel.sent, viewModel.sentTo, from, onUseToken)
          }
        }
      }
    }
    StatusBarScrim(visible = scroll.canScrollBackward)

    // curl and Execute stay in reach while you scroll.
    Surface(
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().imePadding(),
        color = Color.White,
        shadowElevation = 8.dp,
    ) {
      Row(
          Modifier.navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
            onClick = { curl = true },
            modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Text("curl", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Button(
            onClick = viewModel::send,
            enabled = ApiKeys.ready && !viewModel.sending,
            modifier = Modifier.weight(2f).height(48.dp),
        ) {
          if (viewModel.sending) {
            CircularProgressIndicator(
                Modifier.padding(end = 10.dp).size(18.dp),
                color = Brand.Violet,
                strokeWidth = 2.dp,
            )
          }
          Text(
              if (viewModel.sending) "Sending" else "Execute",
              fontSize = 16.sp,
              fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }

  if (curl) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = { curl = false },
        sheetState = state,
        containerColor = Color.White,
    ) {
      CurlSheet(CreateAccessToken.curl(ApiKeys.server, viewModel.body)) {
        scope.launch { state.hide() }.invokeOnCompletion { curl = false }
      }
    }
  }
}

@Composable
private fun Group(
    title: String,
    caption: String? = null,
    modifier: Modifier = Modifier,
    right: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
  Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        SectionTitle(title)
        if (caption != null) {
          Text(caption, color = Brand.Muted, fontSize = 13.sp, lineHeight = 18.sp)
        }
      }
      right?.invoke()
    }
    content()
  }
}

/** The products as cards, two to a row, each with what its token needs. */
@Composable
private fun Products(selected: Product, onSelect: (Product) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Product.entries.chunked(2).forEach { row ->
      Row(
          Modifier.height(IntrinsicSize.Min),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        row.forEach { product ->
          val on = product == selected
          Surface(
              selected = on,
              onClick = { onSelect(product) },
              modifier = Modifier.weight(1f).fillMaxHeight(),
              shape = RoundedCornerShape(12.dp),
              color = if (on) Brand.LavenderLight else Color.White,
              border =
                  if (on) BorderStroke(2.dp, Brand.Violet)
                  else BorderStroke(1.dp, Color.Black.copy(alpha = 0.06f)),
              shadowElevation = 1.dp,
          ) {
            Box {
              Column(
                  Modifier.heightIn(min = 72.dp).padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
              ) {
                Text(
                    product.label,
                    color = Brand.Navy,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    needs(product),
                    color = Brand.Muted,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                )
              }
              if (on) {
                Box(
                    Modifier.align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(20.dp)
                        .background(Brand.Violet, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
              }
            }
          }
        }
      }
    }
  }
}

/** What a product's token needs besides the identifier every token has. */
private fun needs(product: Product): String {
  val names = product.needs.map { it.name }
  return if (names.isEmpty()) "identifier only" else "needs ${names.joinToString(" and ")}"
}

private fun required(product: Product): String {
  val names = product.fields.filter { it.required }.map { it.name }
  return "${names.joinToString(" and ")} ${if (names.size == 1) "is" else "are"} required."
}

@Composable
private fun FieldRow(field: Field) {
  Column(
      Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
          field.name,
          color = Brand.Navy,
          fontFamily = FontFamily.Monospace,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
      )
      Text(field.type, color = Brand.Muted, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
      if (field.required) {
        Text("required", color = Brand.Danger, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
      }
    }
    Text(field.description, color = Brand.Muted, fontSize = 13.sp, lineHeight = 18.sp)
  }
}

@Composable
private fun ResponseView(
    response: Response,
    sent: String,
    server: Server,
    from: String?,
    onUseToken: (String) -> Unit,
) {
  val clipboard = LocalClipboard.current
  val scope = rememberCoroutineScope()
  val ok = response.status in 200..299
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
          response.status?.toString() ?: "Not sent",
          modifier =
              Modifier.background(if (ok) Brand.Success else Brand.Danger, RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 2.dp),
          color = Color.White,
          fontFamily = FontFamily.Monospace,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
      )
      Text(server.label, color = Brand.Muted, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
    }

    response.publicToken?.let { token ->
      BrandCard {
        Column(Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Eyebrow("Public token", modifier = Modifier.weight(1f))
            IconButton(
                onClick = {
                  scope.launch {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("publicToken", token)))
                  }
                }) {
                  Icon(Icons.Copy, "Copy the token", tint = Brand.VioletDeep)
                }
          }
          SelectionContainer {
            Text(
                token,
                modifier = Modifier.padding(end = 12.dp),
                color = Brand.Navy,
                fontFamily = FontFamily.Monospace,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
          }
        }
      }
      WorksWith(sent)
      Button(
          onClick = { onUseToken(token) },
          modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text(
            if (from != null) "Back to $from with this token" else "Use this token in the examples",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
      }
    }

    ResponseBody(response.body, startOpen = response.publicToken == null)
  }
}

/** Which examples a token from [body] works with: each needs its product's required fields. */
@Composable
private fun WorksWith(body: String) {
  val fields = TokenRequest.of("", body).fields
  val missing = Product.entries.associateWith { product -> product.missing(fields).map { it.name } }
  BrandCard {
    Text(
        "Works with",
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
        color = Brand.Navy,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
    )
    Product.entries
        .sortedBy { missing.getValue(it).isNotEmpty() }
        .forEach { product ->
          val lacks = missing.getValue(product)
          val works = lacks.isEmpty()
          Row(
              Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
                Modifier.size(24.dp)
                    .background(if (works) Color(0xFFE3F3EA) else Brand.Lavender, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
              Icon(
                  if (works) Icons.Check else Icons.Close,
                  contentDescription = if (works) "Works" else "Doesn't work",
                  tint = if (works) Brand.Success else Brand.Muted,
                  modifier = Modifier.size(14.dp),
              )
            }
            Text(
                product.label, modifier = Modifier.weight(1f), color = Brand.Navy, fontSize = 15.sp)
            Text(
                if (works) needs(product).replace("needs", "has")
                else "needs ${lacks.joinToString(" and ")}",
                color = Brand.Muted,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
            )
          }
        }
  }
}

/** The raw response, shown when you open it, or right away for an error. */
@Composable
private fun ResponseBody(body: String, startOpen: Boolean) {
  var open by remember(body) { mutableStateOf(startOpen) }
  BrandCard {
    Surface(onClick = { open = !open }, color = Color.Transparent) {
      Row(
          Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
            "Response body",
            modifier = Modifier.weight(1f),
            color = Brand.Navy,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Icon(
            Icons.ChevronRight,
            contentDescription = if (open) "Hide" else "Show",
            tint = Brand.DarkGreyBlue,
            modifier = Modifier.rotate(if (open) 270f else 90f),
        )
      }
    }
    if (open) {
      // Selectable, so you can copy from it.
      SelectionContainer {
        Code(body, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp))
      }
    }
  }
}

/** The same request for your server's terminal. */
@Composable
private fun CurlSheet(command: String, onClose: () -> Unit) {
  val clipboard = LocalClipboard.current
  val scope = rememberCoroutineScope()
  Column(Modifier.padding(horizontal = 24.dp).navigationBarsPadding()) {
    SheetClose(onClose)
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Eyebrow("curl", color = Brand.Violet)
        Text(
            "The same request from your server",
            color = Brand.Navy,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold,
        )
      }
      Text(
          "It reads your key and secret from the ATOMIC_API_KEY and ATOMIC_API_SECRET variables.",
          color = Brand.Muted,
          fontSize = 14.sp,
          lineHeight = 20.sp,
      )
      SelectionContainer { Code(command) }
      Button(
          onClick = {
            scope.launch {
              clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("curl", command)))
            }
          },
          modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text("Copy curl", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@Composable
private fun Code(text: String, modifier: Modifier = Modifier) {
  Text(
      text,
      modifier =
          modifier.fillMaxWidth().background(Brand.Ink, RoundedCornerShape(12.dp)).padding(14.dp),
      color = Brand.LightGreyBlue,
      fontFamily = FontFamily.Monospace,
      fontSize = 12.sp,
      lineHeight = 18.sp,
  )
}
