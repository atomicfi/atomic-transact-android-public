# Agent guide: Manage with Transact.present

This example opens Atomic Transact's Payments Hub, where a user connects accounts and manages their bills and subscriptions, with the Transact Android SDK's `Transact.present` and a `TransactBroadcastReceiver`.

The SDK code is in `src/main/java/financial/atomic/examples/kotlin/present/manage/ManageViewModel.kt`. It's code only, and the examples app doesn't include it. Call `open` from the app's screen with its Activity.

## When you copy this flow into an app

- Get the public token from the app's server, which calls `POST /access-token` with the Atomic API key and secret. Never put the key or secret in the app, and never call `/access-token` from it.
- A Manage token needs only the user's `identifier`. Tokens with the same identifier share one Atomic user and their connected accounts.
- The Payments Hub is a PayLink product: present it with `Config.Scope.PAY_LINK` and `Config.Task(product = Config.Product.MANAGE)`. The task's `apps` picks the Hub's sections.
- Leave `environment` at its default. The SDK picks sandbox or production from the public token.
- Pass the receiver to `Transact.present(context, config, receiver)`. That receiver gets only this presentation's events. One registered with `Transact.registerReceiver` gets every presentation's events.
- Override the typed callbacks, such as `onFinish(taskId: String)`, `onClose(reason: String)` and `onTaskStatusUpdate(taskData: Config.TaskStatusUpdate)`. They run on the main thread, and task status updates can arrive after `onFinish` or `onClose`.
- Keep what the receiver updates in a ViewModel, as this example does, so it survives the Activity being recreated.
- Read connected accounts on the server with `GET /pay-link/accounts` after Atomic's `pay-link-accounts-updated` webhook. To show them in the app's own screens, see `kotlin/native-payments-hub`.
- Users type their merchant credentials only inside Transact. Don't build fields for them in the app.

## Check your work

- `./gradlew :kotlin-present-manage:assembleDebug` from the `examples` folder builds this example. To run the flow on a device, use `kotlin/session/manage` in the examples app, which differs only in the API.
- In sandbox, connect Mocky Subscription and sign in as `test-good`. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

## Docs

Add `.md` to a docs URL for the page as Markdown. https://docs.atomicfi.com/llms.txt lists every page.

- https://docs.atomicfi.com/products/manage/payments-hub
- https://docs.atomicfi.com/products/manage/implementation
- https://docs.atomicfi.com/paylink/guides/connect-accounts
- https://docs.atomicfi.com/paylink/guides/execute-actions
- https://docs.atomicfi.com/paylink/reference/transact-sdk: parameters, events and test users
- https://docs.atomicfi.com/paylink/guides/test-merchants

`gradle/libs.versions.toml` in the `examples` folder pins the SDK version this code compiles against. Where a docs snippet names a class or parameter differently, trust this code for that version.
