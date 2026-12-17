# Deposit with Transact.present in Java

Opens Transact from Java so a user can switch their direct deposit to your account, using `Transact.present` and a `TransactBroadcastReceiver`.

[`DepositViewModel.java`](src/main/java/financial/atomic/examples/java/present/deposit/DepositViewModel.java) has all the SDK code. It builds a `Config` for a deposit task with `Config.builder` and the user-link scope, and passes a receiver to `Transact.present`. Its events are `LiveData`, for your screen to observe.

This example is code only, and the examples app doesn't include it. To try the flow on a device, run [`kotlin/session/deposit`](../../../kotlin/session/deposit), which opens the same flow from Kotlin.

In sandbox, sign in to any payroll provider as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

The same code in Kotlin is in [`kotlin/present/deposit`](../../../kotlin/present/deposit).

## Docs

- [Deposit implementation guide](https://docs.atomicfi.com/products/deposit/implementation)
- [UserLink Transact SDK reference](https://docs.atomicfi.com/reference/transact-sdk): every parameter, event and test user
- [Transact events](https://docs.atomicfi.com/guides/transact-events)
- [Webhooks](https://docs.atomicfi.com/reference/webhooks), to confirm the switch on your server
