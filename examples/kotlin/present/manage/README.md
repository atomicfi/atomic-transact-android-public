# Manage with Transact.present

Opens Transact's Payments Hub, where a user connects accounts, reviews their bills and subscriptions, and cancels or pauses them, using `Transact.present` and a `TransactBroadcastReceiver`.

[`ManageViewModel.kt`](src/main/java/financial/atomic/examples/kotlin/present/manage/ManageViewModel.kt) has all the SDK code. It builds a `Config` for a manage task with the pay-link scope, and passes a receiver to `Transact.present`.

This example is code only, and the examples app doesn't include it. To try the flow on a device, run [`kotlin/session/manage`](../../session/manage), which differs only in the API. Its `MainActivity.kt` calls `open` the same way your screen would.

In sandbox, connect Mocky Subscription and sign in as `test-good`. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

The same flow with `TransactSession` is in [`kotlin/session/manage`](../../session/manage). To build the Payments Hub into your own screens instead, see [`kotlin/native-payments-hub`](../../native-payments-hub).

## Docs

- [Payments Hub integration guide](https://docs.atomicfi.com/products/manage/payments-hub)
- [Manage implementation guide](https://docs.atomicfi.com/products/manage/implementation)
- [Connect accounts](https://docs.atomicfi.com/paylink/guides/connect-accounts) and [execute actions](https://docs.atomicfi.com/paylink/guides/execute-actions)
- [PayLink Transact SDK reference](https://docs.atomicfi.com/paylink/reference/transact-sdk): every parameter, event and test user
- [Test merchants](https://docs.atomicfi.com/paylink/guides/test-merchants)
