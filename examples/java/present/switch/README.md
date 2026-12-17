# Switch with Transact.present in Java

Opens Transact from Java so a user can change the card they pay a merchant with, using `Transact.present` and a `TransactBroadcastReceiver`.

[`SwitchViewModel.java`](src/main/java/financial/atomic/examples/java/present/paymentswitch/SwitchViewModel.java) has all the SDK code. It builds a `Config` for a switch task with `Config.builder` and the pay-link scope. Its receiver answers Transact's request for the card with `Transact.sendData`. Its events are `LiveData`, for your screen to observe.

This example is code only, and the examples app doesn't include it. To try the flow on a device, run [`kotlin/session/switch`](../../../kotlin/session/switch), which opens the same flow from Kotlin.

In sandbox, sign in to any merchant as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start. Sandbox accepts only Basis Theory's test cards, and the app sends `5100000000000008`.

The same code in Kotlin is in [`kotlin/present/switch`](../../../kotlin/present/switch).

## Docs

- [Switch implementation guide](https://docs.atomicfi.com/products/switch/implementation)
- [Just-in-time card data](https://docs.atomicfi.com/paylink/guides/jit-flow), for answering the request for the card
- [PayLink Transact SDK reference](https://docs.atomicfi.com/paylink/reference/transact-sdk): every parameter, event, test user and test card
- [Create Access Token](https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token): a Switch token needs the user's identity. This example sends the card through `onDataRequest`
