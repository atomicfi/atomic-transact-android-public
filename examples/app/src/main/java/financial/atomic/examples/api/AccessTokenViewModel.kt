package financial.atomic.examples.api

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import financial.atomic.examples.kotlin.ui.ApiKeys
import financial.atomic.examples.kotlin.ui.CreateAccessToken
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Product
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Response
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Server
import kotlinx.coroutines.launch

class AccessTokenViewModel : ViewModel() {
  var product by mutableStateOf(Product.Deposit)
    private set

  var body by mutableStateOf(Product.Deposit.example)

  /** Shows the body as JSON instead of a form. */
  var json by mutableStateOf(false)

  var response by mutableStateOf<Response?>(null)
    private set

  var sending by mutableStateOf(false)
    private set

  /** The body [response] answered, which the token's check reads. */
  var sent by mutableStateOf("")
    private set

  /** The server [response] came from. */
  var sentTo by mutableStateOf(Server.Sandbox)
    private set

  /** Replaces the body with the product's example. */
  fun choose(product: Product) {
    this.product = product
    body = product.example
    response = null
  }

  /** Shows a request the Create token sheet sent. */
  fun show(call: CreateAccessToken.Call) {
    product = call.product
    body = call.body
    sent = call.body
    sentTo = call.server
    response = call.response
  }

  fun send() {
    if (sending) return
    val chosen = product
    val server = ApiKeys.server
    val request = body
    sending = true
    response = null
    sent = request
    sentTo = server
    viewModelScope.launch {
      val result = CreateAccessToken.send(server, ApiKeys.key, ApiKeys.secret, request)
      CreateAccessToken.last = CreateAccessToken.Call(chosen, server, request, result)
      response = result
      sending = false
    }
  }
}
