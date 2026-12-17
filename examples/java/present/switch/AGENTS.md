# Agent guide: Switch with Transact.present in Java

This example opens Atomic Transact from Java so a user can change the card they pay a merchant with, with the Transact Android SDK's `Transact.present` and a `TransactBroadcastReceiver`.

The SDK code is in `src/main/java/financial/atomic/examples/java/present/paymentswitch/SwitchViewModel.java`. It's code only, and the examples app doesn't include it. Call `open` from the app's screen with its Activity, and observe `getEvents()`.

## When you copy this flow into an app

- Get the public token from the app's server, which calls `POST /access-token` with the Atomic API key and secret. Never put the key or secret in the app, and never call `/access-token` from it.
- A Switch token needs the user's `identity` and their `cards` or `accounts`. A request with card data goes to `sandbox-pci.atomicfi.com` or `pci.atomicfi.com`, not the regular API host.
- Switch is a PayLink product: present it with `Config.Scope.PAY_LINK` and a task built with `Config.Task.builder().product(Config.Product.SWITCH)`.
- Build the `Config` with `Config.builder(publicToken, scope, tasks)`, and nested types such as `Config.Task` and `Config.Theme` with their `builder()`, not with positional nulls. Builder calls keep compiling when a release adds options.
- Leave `environment` at its default. The SDK picks sandbox or production from the public token.
- Call `Transact.present(context, config, receiver)`. The `Transact` functions are static, so Java doesn't need `Transact.Companion`. The receiver passed to `present` gets only this presentation's events. One registered with `Transact.registerReceiver` gets every presentation's events.
- Override the typed callbacks, such as `onFinish(String taskId)`, `onClose(String reason)` and `onTaskStatusUpdate(Config.TaskStatusUpdate taskData)`. They run on the main thread, and task status updates can arrive after `onFinish` or `onClose`.
- Keep what the receiver updates in a ViewModel, as this example does, so it survives the Activity being recreated.
- Answer the receiver's `onDataRequest(fields, taskId, userId, identifier)` with `Transact.sendData(context, instanceId, data)`. The receiver's `getInstanceId()` sends the data to this presentation only. Don't answer when the server sends the card with `PUT /user` instead.
- Replace the hardcoded sandbox card with the user's card from the app's server. Never keep a card number in the app's code. Sandbox accepts only Basis Theory's test cards, such as `5100000000000008`.
- Confirm the switch on the server from the `task-status-updated` webhook.
- Users type their merchant credentials only inside Transact. Don't build fields for them in the app.

## Check your work

- `./gradlew :java-present-switch:assembleDebug` from the `examples` folder builds this example. To run the flow on a device, use `kotlin/session/switch` in the examples app, which opens the same flow from Kotlin.
- In sandbox, sign in to any merchant as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

## Docs

Add `.md` to a docs URL for the page as Markdown. https://docs.atomicfi.com/llms.txt lists every page.

- https://docs.atomicfi.com/products/switch/implementation
- https://docs.atomicfi.com/paylink/guides/jit-flow: answering the request for the card
- https://docs.atomicfi.com/paylink/reference/transact-sdk: parameters, events, test users and test cards
- https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token
- https://docs.atomicfi.com/paylink/reference/webhooks

`gradle/libs.versions.toml` in the `examples` folder pins the SDK version this code compiles against. Where a docs snippet names a class or parameter differently, trust this code for that version.
