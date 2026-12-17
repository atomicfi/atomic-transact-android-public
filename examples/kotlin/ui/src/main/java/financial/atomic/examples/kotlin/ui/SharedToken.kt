package financial.atomic.examples.kotlin.ui

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.mutableStateOf
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Field
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Product
import org.json.JSONArray
import org.json.JSONObject

/** The public token every example starts with, so it's pasted once on the examples list. */
val SharedPublicToken = mutableStateOf("")

/** What Create token sent for the token it made. A pasted token has none. */
val SharedTokenRequest = mutableStateOf<TokenRequest?>(null)

/** The fields a Create Access Token body filled in, so an example can check the token suits it. */
class TokenRequest(val token: String, val fields: Set<String>) {
  companion object {
    /** Reads the top-level fields that have a value. */
    fun of(token: String, body: String): TokenRequest {
      val json = runCatching { JSONObject(body) }.getOrNull()
      val filled =
          json
              ?.keys()
              ?.asSequence()
              ?.filter {
                when (val value = json.opt(it)) {
                  null,
                  JSONObject.NULL -> false
                  is JSONArray -> value.length() > 0
                  is JSONObject -> value.length() > 0
                  is String -> value.isNotBlank()
                  else -> true
                }
              }
              ?.toSet()
      return TokenRequest(token, filled.orEmpty())
    }
  }
}

/** Whether a token suits a product. */
internal sealed interface TokenCheck {
  /** Create token made it with what the product needs. */
  data object Ready : TokenCheck

  /** Create token made it without these required [fields]. */
  class Missing(val fields: List<Field>) : TokenCheck

  /** Pasted, so the app can't tell what's in it. */
  data object Unknown : TokenCheck
}

/** Checks [token] against the fields Create Access Token requires for [product]. */
internal fun checkToken(token: String, product: Product): TokenCheck {
  val request = SharedTokenRequest.value?.takeIf { it.token == token } ?: return TokenCheck.Unknown
  val missing = product.missing(request.fields)
  return if (missing.isEmpty()) TokenCheck.Ready else TokenCheck.Missing(missing)
}

/** Gives every example [token], and what its request sent so each can check it. */
fun useToken(token: String, body: String) {
  SharedPublicToken.value = token
  SharedTokenRequest.value = TokenRequest.of(token, body)
}

/**
 * Opens the examples app's Atomic API page from an example, with [product] picked.
 *
 * @param showResponse Shows the last request's response instead of a new request.
 */
fun openCreateToken(context: Context, product: String, showResponse: Boolean = false) {
  context.startActivity(
      Intent()
          .setClassName(context, "financial.atomic.examples.api.AtomicApiActivity")
          .putExtra("product", product)
          .putExtra("response", showResponse))
}
