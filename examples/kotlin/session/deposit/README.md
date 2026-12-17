# Deposit with TransactSession

Opens Transact so a user can switch their direct deposit to your account, using `TransactSession`.

[`DepositViewModel.kt`](src/main/java/financial/atomic/examples/kotlin/session/deposit/DepositViewModel.kt) has all the SDK code. It creates a session, sets its callbacks and presents a deposit task with the user-link scope. `MainActivity.kt` shows the screen from [`kotlin/ui`](../../ui), which the examples share.

Run the `app` run configuration, or `./gradlew :app:installDebug` from the `examples` folder, and pick **Deposit** under **TransactSession**. Paste a public token and tap **Start Deposit Switch**. The [examples README](../../../README.md#get-a-public-token) explains how to get a token.

![The Deposit flow. A token with bank accounts turns on Start Deposit Switch. While Transact runs, each callback adds an event to the Activity log, and an event opens the code that logged it. A token without accounts turns the button off.](docs/flow.webp)

In sandbox, sign in to any payroll provider as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

The same flow with `Transact.present` is in [`kotlin/present/deposit`](../../present/deposit).

## Docs

- [Deposit implementation guide](https://docs.atomicfi.com/products/deposit/implementation)
- [UserLink Transact SDK reference](https://docs.atomicfi.com/reference/transact-sdk): every parameter, event and test user
- [Transact events](https://docs.atomicfi.com/guides/transact-events)
- [Webhooks](https://docs.atomicfi.com/reference/webhooks), to confirm the switch on your server
