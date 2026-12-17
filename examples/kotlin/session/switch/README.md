# Switch with TransactSession

Opens Transact so a user can change the card they pay a merchant with, using `TransactSession`.

[`SwitchViewModel.kt`](src/main/java/financial/atomic/examples/kotlin/session/paymentswitch/SwitchViewModel.kt) has all the SDK code. It presents a switch task with the pay-link scope, and its `onDataRequest` returns the card when Transact asks for it. `MainActivity.kt` shows the screen from [`kotlin/ui`](../../ui), which the examples share.

Run the `app` run configuration, or `./gradlew :app:installDebug` from the `examples` folder, and pick **Switch** under **TransactSession**. Paste a public token and tap **Start Payment Switch**. The [examples README](../../../README.md#get-a-public-token) explains how to get a token.

![The Switch flow. A token with the user's identity turns on Start Payment Switch. While Transact runs, each callback adds an event to the Activity log, including Transact asking for the card, and an event opens the code that logged it. A token without identity turns the button off.](docs/flow.webp)

In sandbox, sign in to any merchant as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start. Sandbox accepts only Basis Theory's test cards, and the app sends `5100000000000008`.

The same flow with `Transact.present` is in [`kotlin/present/switch`](../../present/switch).

## Docs

- [Switch implementation guide](https://docs.atomicfi.com/products/switch/implementation)
- [Just-in-time card data](https://docs.atomicfi.com/paylink/guides/jit-flow), for answering the request for the card
- [PayLink Transact SDK reference](https://docs.atomicfi.com/paylink/reference/transact-sdk): every parameter, event, test user and test card
- [Create Access Token](https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token): a Switch token needs the user's identity. This example sends the card through `onDataRequest`
