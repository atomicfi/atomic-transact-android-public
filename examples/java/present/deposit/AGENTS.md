# Agent guide: Deposit with Transact.present in Java

This example opens Atomic Transact from Java so a user can switch their direct deposit, with the Transact Android SDK's `Transact.present` and a `TransactBroadcastReceiver`.

The SDK code is in `src/main/java/financial/atomic/examples/java/present/deposit/DepositViewModel.java`. It's code only, and the examples app doesn't include it. Call `open` from the app's screen with its Activity, and observe `getEvents()`.

## When you copy this flow into an app

- Get the public token from the app's server, which calls `POST /access-token` with the Atomic API key and secret. Never put the key or secret in the app, and never call `/access-token` from it.
- A Deposit token needs the user's bank `accounts` as well as their `identifier`, unless the app's server sends them later in the just-in-time flow (https://docs.atomicfi.com/guides/jit-flow).
- Deposit is a UserLink product: present it with `Config.Scope.USER_LINK` and a task built with `Config.Task.builder().product(Config.Product.DEPOSIT)`.
- Build the `Config` with `Config.builder(publicToken, scope, tasks)`, and nested types such as `Config.Task` and `Config.Theme` with their `builder()`, not with positional nulls. Builder calls keep compiling when a release adds options.
- Leave `environment` at its default. The SDK picks sandbox or production from the public token.
- Call `Transact.present(context, config, receiver)`. The `Transact` functions are static, so Java doesn't need `Transact.Companion`. The receiver passed to `present` gets only this presentation's events. One registered with `Transact.registerReceiver` gets every presentation's events.
- Override the typed callbacks, such as `onFinish(String taskId)`, `onClose(String reason)` and `onTaskStatusUpdate(Config.TaskStatusUpdate taskData)`. They run on the main thread, and task status updates can arrive after `onFinish` or `onClose`.
- Keep what the receiver updates in a ViewModel, as this example does, so it survives the Activity being recreated.
- Confirm the switch on the server from the `task-status-updated` webhook. Client events say what the user did in Transact.
- Users type their payroll credentials only inside Transact. Don't build fields for them in the app.

## Check your work

- `./gradlew :java-present-deposit:assembleDebug` from the `examples` folder builds this example. To run the flow on a device, use `kotlin/session/deposit` in the examples app, which opens the same flow from Kotlin.
- In sandbox, sign in to any payroll provider as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

## Docs

Add `.md` to a docs URL for the page as Markdown. https://docs.atomicfi.com/llms.txt lists every page.

- https://docs.atomicfi.com/products/deposit/implementation
- https://docs.atomicfi.com/reference/transact-sdk: parameters, events and test users
- https://docs.atomicfi.com/guides/transact-events
- https://docs.atomicfi.com/reference/webhooks

`gradle/libs.versions.toml` in the `examples` folder pins the SDK version this code compiles against. Where a docs snippet names a class or parameter differently, trust this code for that version.
