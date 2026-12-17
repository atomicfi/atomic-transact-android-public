# Switch with Transact.present

Opens Transact so a user can change the card they pay a merchant with, using `Transact.present` and a `TransactBroadcastReceiver`.

[`SwitchViewModel.kt`](src/main/java/financial/atomic/examples/kotlin/present/paymentswitch/SwitchViewModel.kt) has all the SDK code. It presents a switch task with the pay-link scope. Its receiver answers Transact's request for the card with `Transact.sendData`.

This example is code only, and the examples app doesn't include it. To try the flow on a device, run [`kotlin/session/switch`](../../session/switch), which differs only in the API. Its `MainActivity.kt` calls `open` the same way your screen would.

In sandbox, sign in to any merchant as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start. Sandbox accepts only Basis Theory's test cards, and the app sends `5100000000000008`.

The same flow with `TransactSession` is in [`kotlin/session/switch`](../../session/switch).

## Docs

- [Switch implementation guide](https://docs.atomicfi.com/products/switch/implementation)
- [Just-in-time card data](https://docs.atomicfi.com/paylink/guides/jit-flow), for answering the request for the card
- [PayLink Transact SDK reference](https://docs.atomicfi.com/paylink/reference/transact-sdk): every parameter, event, test user and test card
- [Create Access Token](https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token): a Switch token needs the user's identity. This example sends the card through `onDataRequest`
