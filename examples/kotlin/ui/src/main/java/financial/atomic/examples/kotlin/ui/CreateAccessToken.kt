package financial.atomic.examples.kotlin.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/**
 * Create Access Token, the call your server makes to get a public token for Transact.
 *
 * https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token
 */
object CreateAccessToken {
  const val PATH = "/access-token"

  /** Atomic's API hosts. Keys work only on the host they're for. */
  enum class Server(val label: String, val url: String) {
    Sandbox("Sandbox", "https://sandbox-api.atomicfi.com"),
    Production("Production", "https://api.atomicfi.com"),
  }

  /**
   * A request body field, as the API reference describes it.
   *
   * @param example What the form adds when you add this optional field.
   * @param choices The values an enum inside this field takes, by its name.
   * @param what What an example's token hint calls this field.
   */
  class Field(
      val name: String,
      val type: String,
      val required: Boolean,
      val description: String,
      val example: (() -> Any)? = null,
      val choices: Map<String, List<String>> = emptyMap(),
      val what: String = name,
  )

  /** What each product's token needs, with a body that works in sandbox. */
  enum class Product(val label: String, val example: String, val fields: List<Field>) {
    Deposit(
        "Deposit",
        """
        {
          "identifier": "$IDENTIFIER",
          "accounts": [
            {
              "accountNumber": "220000000",
              "routingNumber": "110000000",
              "type": "checking",
              "title": "Premier Plus Checking"
            }
          ],
          "condensed": true
        }
        """
            .trimIndent(),
        listOf(
            identifier,
            Field(
                "accounts",
                "array",
                true,
                "Where the deposit goes. Each account has accountNumber, routingNumber, type " +
                    "(checking or savings) and title.",
                choices = mapOf("type" to listOf("checking", "savings")),
                what = "the user's bank accounts",
            ),
            Field(
                "identity",
                "object",
                false,
                "ssn, dateOfBirth, phone and email. Some payroll connections need it.",
                example = { JSONObject(Switch.example).getJSONObject("identity") },
            ),
            tokenLifetime,
        ),
    ),
    Switch(
        "Switch",
        """
        {
          "identifier": "$IDENTIFIER",
          "identity": {
            "firstName": "Jane",
            "lastName": "Doe",
            "address": "123 Main Street",
            "city": "New York",
            "state": "NY",
            "postalCode": "12345"
          },
          "condensed": true
        }
        """
            .trimIndent(),
        listOf(
            identifier,
            Field(
                "identity",
                "object",
                true,
                "firstName, lastName, address, city, state (two letters) and postalCode. phone " +
                    "and email are optional.",
                what = "the user's identity",
            ),
            Field(
                "cards",
                "array",
                false,
                "Leave it out here. The Switch example sends the card when Transact asks, " +
                    "through onDataRequest.",
            ),
            tokenLifetime,
        ),
    ),
    Manage("Manage", identifierOnly(), listOf(identifier, tokenLifetime)),
    PaymentsHub("Payments Hub", identifierOnly(), listOf(identifier, tokenLifetime));

    /** The required fields besides the identifier every token has. */
    val needs: List<Field>
      get() = fields.filter { it.required && it != identifier }

    /** The required fields a body leaves out, given the top-level fields it [filled]. */
    fun missing(filled: Set<String>): List<Field> =
        fields.filter { it.required && it.name !in filled }
  }

  /** What Atomic returned, or why the request didn't go out. */
  class Response(val status: Int?, val body: String, val publicToken: String? = null) {
    /** One line for an error: the status and Atomic's message, when it sent one. */
    val problem: String
      get() {
        val message = runCatching { JSONObject(body).optString("message") }.getOrNull()
        return when {
          status == null -> body
          message.isNullOrBlank() -> "$status: ${body.take(200)}"
          else -> "$status: $message"
        }
      }
  }

  /** A request this app sent and what came back. */
  class Call(val product: Product, val server: Server, val body: String, val response: Response)

  /** The last request, so an example's snackbar can show its response on the Atomic API page. */
  var last by mutableStateOf<Call?>(null)

  suspend fun send(server: Server, apiKey: String, apiSecret: String, body: String): Response {
    try {
      JSONObject(body)
    } catch (e: JSONException) {
      return Response(null, "The body isn't valid JSON: ${e.message}")
    }
    return withContext(Dispatchers.IO) {
      val connection = URL(server.url + PATH).openConnection() as HttpURLConnection
      try {
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.connectTimeout = 10_000
        connection.readTimeout = 30_000
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("x-api-key", apiKey)
        connection.setRequestProperty("x-api-secret", apiSecret)
        connection.outputStream.use { it.write(body.toByteArray()) }
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        // A 200 body is {"data": {"publicToken": "..."}}.
        val token =
            if (status == 200) {
              runCatching { JSONObject(text).getJSONObject("data").getString("publicToken") }
                  .getOrNull()
            } else null
        Response(status, pretty(text), token)
      } catch (e: IOException) {
        Response(null, "Couldn't reach ${server.url}: $e")
      } finally {
        connection.disconnect()
      }
    }
  }

  /** The same request for your server's terminal. It reads the key and secret from variables. */
  fun curl(server: Server, body: String): String =
      listOf(
              "curl -X POST ${server.url}$PATH \\",
              "  -H \"Content-Type: application/json\" \\",
              "  -H \"x-api-key: \$ATOMIC_API_KEY\" \\",
              "  -H \"x-api-secret: \$ATOMIC_API_SECRET\" \\",
              // A ' in the body would end the shell's quote, so each one is written as '\''.
              "  -d '${body.trim().replace("'", "'\\''")}'",
          )
          .joinToString("\n")

  fun pretty(json: String): String =
      runCatching { JSONObject(json).toString(2).replace("\\/", "/") }.getOrDefault(json)
}

/** Your API key, secret and server. They stay in memory, so they're gone when the app closes. */
object ApiKeys {
  var server by mutableStateOf(CreateAccessToken.Server.Sandbox)
  var key by mutableStateOf("")
  var secret by mutableStateOf("")

  val ready: Boolean
    get() = key.isNotEmpty() && secret.isNotEmpty()
}

// Tokens with the same identifier share one Atomic user, so accounts connected in one example show
// up in the others. The random part keeps developers who share an API key apart. It lasts until the
// app closes.
private val IDENTIFIER = "transact-android-example-${UUID.randomUUID().toString().take(8)}"

private val identifier =
    CreateAccessToken.Field(
        "identifier",
        "string",
        true,
        "Your ID for the user. Tokens with the same identifier share one Atomic user.",
    )

private val tokenLifetime =
    CreateAccessToken.Field(
        "tokenLifetime",
        "integer",
        false,
        "Seconds the token lasts, from 1800 to 2592000. Defaults to 86400.",
        example = { 86400 },
    )

private fun identifierOnly() =
    """
    {
      "identifier": "$IDENTIFIER",
      "condensed": true
    }
    """
        .trimIndent()
