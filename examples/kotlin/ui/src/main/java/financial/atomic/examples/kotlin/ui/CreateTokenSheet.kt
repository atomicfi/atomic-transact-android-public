package financial.atomic.examples.kotlin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Product
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Server
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/**
 * The token card's Create token row. It opens a sheet that makes a [product] token with your keys,
 * then shows a snackbar with a way to the response.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTokenRow(product: String, snackbar: SnackbarHostState) {
  val context = LocalContext.current
  val kind = Product.entries.first { it.label == product }
  val scope = rememberCoroutineScope()
  var open by remember { mutableStateOf(false) }

  LinkRow(Icons.Key, "Create a $product token", "Call POST /access-token with a $product body") {
    open = true
  }

  if (open) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val close: () -> Unit = { scope.launch { state.hide() }.invokeOnCompletion { open = false } }
    ModalBottomSheet(
        onDismissRequest = { open = false },
        sheetState = state,
        containerColor = Color.White,
    ) {
      CreateTokenSheet(
          kind,
          onClose = close,
          onEdit = {
            close()
            openCreateToken(context, product)
          },
          onCreated = { call ->
            close()
            scope.launch {
              val result =
                  snackbar.showSnackbar(
                      "Made a ${call.server.label.lowercase()} $product token.",
                      actionLabel = "See response",
                      duration = SnackbarDuration.Long,
                  )
              if (result == SnackbarResult.ActionPerformed) {
                openCreateToken(context, product, showResponse = true)
              }
            }
          },
      )
    }
  }
}

@Composable
private fun CreateTokenSheet(
    product: Product,
    onClose: () -> Unit,
    onEdit: () -> Unit,
    onCreated: (CreateAccessToken.Call) -> Unit,
) {
  val scope = rememberCoroutineScope()
  var sending by remember { mutableStateOf(false) }
  var problem by remember { mutableStateOf<String?>(null) }

  Column(Modifier.padding(horizontal = 24.dp).navigationBarsPadding().imePadding()) {
    SheetClose(onClose)
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Eyebrow("${product.label} · POST ${CreateAccessToken.PATH}", color = Brand.Violet)
        Text(
            "Create a ${product.label} token",
            color = Brand.Navy,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold,
        )
      }
      Text(
          "Makes the call your server makes, with your own keys.",
          color = Brand.Muted,
          fontSize = 14.sp,
          lineHeight = 20.sp,
      )
      ServerChoice()
      KeyFields()
      Sends(product, onEdit)
      problem?.let { Text(it, color = Brand.Danger, fontSize = 13.sp, lineHeight = 18.sp) }
      Button(
          onClick = {
            sending = true
            problem = null
            scope.launch {
              val server = ApiKeys.server
              val response =
                  CreateAccessToken.send(server, ApiKeys.key, ApiKeys.secret, product.example)
              val call = CreateAccessToken.Call(product, server, product.example, response)
              CreateAccessToken.last = call
              sending = false
              val token = response.publicToken
              if (token == null) {
                problem = response.problem
              } else {
                useToken(token, product.example)
                onCreated(call)
              }
            }
          },
          enabled = ApiKeys.ready && !sending,
          modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        if (sending) {
          CircularProgressIndicator(
              Modifier.padding(end = 10.dp).size(18.dp),
              color = Brand.Violet,
              strokeWidth = 2.dp,
          )
        }
        Text(
            if (sending) "Creating" else "Create token",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

/** What the sheet's request sends, with a way to change it on the Atomic API page. */
@Composable
private fun Sends(product: Product, onEdit: () -> Unit) {
  val body = remember(product) { JSONObject(product.example) }
  Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      color = Brand.LavenderLight,
      border = BorderStroke(1.dp, Brand.Lavender),
  ) {
    Column(Modifier.padding(start = 14.dp, end = 4.dp, bottom = 12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "What it sends",
            modifier = Modifier.weight(1f),
            color = Brand.Navy,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        TextButton(onClick = onEdit) {
          Text("Edit in Atomic API", color = Brand.VioletDeep, fontSize = 13.sp)
          Icon(
              Icons.ChevronRight,
              contentDescription = null,
              tint = Brand.VioletDeep,
              modifier = Modifier.size(16.dp),
          )
        }
      }
      body.keys().forEach { key ->
        Row(Modifier.padding(end = 10.dp, bottom = 4.dp)) {
          Text(
              key,
              modifier = Modifier.width(96.dp),
              color = Brand.Muted,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              lineHeight = 18.sp,
          )
          Text(
              summary(body.opt(key)),
              color = Brand.Navy,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              lineHeight = 18.sp,
          )
        }
      }
    }
  }
}

/** A short form of a body value, such as an account's title or a person's name. */
private fun summary(value: Any?): String =
    when (value) {
      is JSONArray -> (0 until value.length()).joinToString { summary(value.opt(it)) }
      is JSONObject ->
          value.optString("title").ifBlank {
            value
                .keys()
                .asSequence()
                .map(value::opt)
                .filterIsInstance<String>()
                .take(2)
                .joinToString(" ")
          }
      else -> value.toString()
    }

/** Sandbox or production, shared by the Create token sheet and the Atomic API page. */
@Composable
fun ServerChoice(showUrl: Boolean = false) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    PillTabs(Server.entries.map { it.label }, Server.entries.indexOf(ApiKeys.server)) {
      ApiKeys.server = Server.entries[it]
    }
    if (showUrl) {
      Text(
          ApiKeys.server.url,
          color = Brand.Muted,
          fontFamily = FontFamily.Monospace,
          fontSize = 12.sp,
          lineHeight = 18.sp,
      )
    }
  }
}

/** Your API key and secret, from Credentials in the Atomic Console. */
@Composable
fun KeyFields() {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    OutlinedTextField(
        value = ApiKeys.key,
        onValueChange = { ApiKeys.key = it.trim() },
        label = { Text("x-api-key") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = ApiKeys.secret,
        onValueChange = { ApiKeys.secret = it.trim() },
        label = { Text("x-api-secret") },
        supportingText = { Text("Kept in memory until the app closes.") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
        modifier = Modifier.fillMaxWidth(),
    )
  }
}

/** The snackbar at the bottom of an example's screen. */
@Composable
fun BoxScope.BrandSnackbarHost(state: SnackbarHostState) {
  Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp)) {
    SnackbarHost(state) {
      Snackbar(
          it,
          shape = RoundedCornerShape(12.dp),
          containerColor = Brand.Ink,
          contentColor = Color.White,
          actionColor = Brand.VioletOnDark,
      )
    }
  }
}
