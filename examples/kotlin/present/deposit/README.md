# Deposit with Transact.present

Opens Transact so a user can switch their direct deposit to your account, using `Transact.present` and a `TransactBroadcastReceiver`.

[`DepositViewModel.kt`](src/main/java/financial/atomic/examples/kotlin/present/deposit/DepositViewModel.kt) has all the SDK code. It builds a `Config` for a deposit task with the user-link scope, and passes a receiver to `Transact.present`.

This example is code only, and the examples app doesn't include it. To try the flow on a device, run [`kotlin/session/deposit`](../../session/deposit), which differs only in the API. Its `MainActivity.kt` calls `open` the same way your screen would.

In sandbox, sign in to any payroll provider as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

The same flow with `TransactSession` is in [`kotlin/session/deposit`](../../session/deposit).

## Docs

- [Deposit implementation guide](https://docs.atomicfi.com/products/deposit/implementation)
- [UserLink Transact SDK reference](https://docs.atomicfi.com/reference/transact-sdk): every parameter, event and test user
- [Transact events](https://docs.atomicfi.com/guides/transact-events)
- [Webhooks](https://docs.atomicfi.com/reference/webhooks), to confirm the switch on your server
