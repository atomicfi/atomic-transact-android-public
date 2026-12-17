# Manage with Transact.present in Java

Opens Transact's Payments Hub from Java, where a user connects accounts, reviews their bills and subscriptions, and cancels or pauses them, using `Transact.present` and a `TransactBroadcastReceiver`.

[`ManageViewModel.java`](src/main/java/financial/atomic/examples/java/present/manage/ManageViewModel.java) has all the SDK code. It builds a `Config` for a manage task with `Config.builder` and the pay-link scope, and passes a receiver to `Transact.present`. Its events are `LiveData`, for your screen to observe.

This example is code only, and the examples app doesn't include it. To try the flow on a device, run [`kotlin/session/manage`](../../../kotlin/session/manage), which opens the same flow from Kotlin.

In sandbox, connect Mocky Subscription and sign in as `test-good`. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

The same code in Kotlin is in [`kotlin/present/manage`](../../../kotlin/present/manage).

## Docs

- [Payments Hub integration guide](https://docs.atomicfi.com/products/manage/payments-hub)
- [Manage implementation guide](https://docs.atomicfi.com/products/manage/implementation)
- [Connect accounts](https://docs.atomicfi.com/paylink/guides/connect-accounts) and [execute actions](https://docs.atomicfi.com/paylink/guides/execute-actions)
- [PayLink Transact SDK reference](https://docs.atomicfi.com/paylink/reference/transact-sdk): every parameter, event and test user
- [Test merchants](https://docs.atomicfi.com/paylink/guides/test-merchants)
