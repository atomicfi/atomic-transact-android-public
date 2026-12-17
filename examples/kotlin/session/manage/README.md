# Manage with TransactSession

Opens Transact's Payments Hub, where a user connects accounts, reviews their bills and subscriptions, and cancels or pauses them, using `TransactSession`.

[`ManageViewModel.kt`](src/main/java/financial/atomic/examples/kotlin/session/manage/ManageViewModel.kt) has all the SDK code. It presents a manage task with the pay-link scope. `MainActivity.kt` shows the screen from [`kotlin/ui`](../../ui), which the examples share.

Run the `app` run configuration, or `./gradlew :app:installDebug` from the `examples` folder, and pick **Manage** under **TransactSession**. Paste a public token and tap **Open Payments Hub**. The [examples README](../../../README.md#get-a-public-token) explains how to get a token.

![The Manage flow. Any token from Create token turns on Open Payments Hub. While Transact runs, each callback adds an event to the Activity log, and an event opens the code that logged it.](docs/flow.webp)

In sandbox, connect Mocky Subscription and sign in as `test-good`. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

The same flow with `Transact.present` is in [`kotlin/present/manage`](../../present/manage). To build the Payments Hub into your own screens instead, see [`kotlin/native-payments-hub`](../../native-payments-hub).

## Docs

- [Payments Hub integration guide](https://docs.atomicfi.com/products/manage/payments-hub)
- [Manage implementation guide](https://docs.atomicfi.com/products/manage/implementation)
- [Connect accounts](https://docs.atomicfi.com/paylink/guides/connect-accounts) and [execute actions](https://docs.atomicfi.com/paylink/guides/execute-actions)
- [PayLink Transact SDK reference](https://docs.atomicfi.com/paylink/reference/transact-sdk): every parameter, event and test user
- [Test merchants](https://docs.atomicfi.com/paylink/guides/test-merchants)
