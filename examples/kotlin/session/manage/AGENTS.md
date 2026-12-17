# Agent guide: Manage with TransactSession

This app opens Atomic Transact's Payments Hub, where a user connects accounts and manages their bills and subscriptions, with the Transact Android SDK's `TransactSession`.

The SDK code is in `src/main/java/financial/atomic/examples/kotlin/session/manage/ManageViewModel.kt`. `MainActivity.kt` shows `LaunchScreen` from `kotlin/ui`, the look the examples share. It has no SDK code.

## When you copy this flow into an app

- Get the public token from the app's server, which calls `POST /access-token` with the Atomic API key and secret. Never put the key or secret in the app, and never call `/access-token` from it.
- A Manage token needs only the user's `identifier`. Tokens with the same identifier share one Atomic user and their connected accounts.
- The Payments Hub is a PayLink product: present it with `Config.Scope.PAY_LINK` and `Config.Task(product = Config.Product.MANAGE)`. The task's `apps` picks the Hub's sections.
- Leave `environment` at its default. The SDK picks sandbox or production from the public token.
- Set the session's callbacks before calling `present`. They run on the main thread, and task status updates can arrive after `onCompletion`.
- Point the callbacks at a ViewModel, not an Activity. A presentation holds its session, and whatever the callbacks capture, until cleanup.
- Read connected accounts on the server with `GET /pay-link/accounts` after Atomic's `pay-link-accounts-updated` webhook. To show them in the app's own screens, see `kotlin/native-payments-hub`.
- Leave out `onExamples` and the **Examples** button. They go back to the examples app's list.
- `log` and `ActivityLog` fill this app's Activity section. In an app, handle each callback the way the app needs.
- Leave out the `assets.srcDir` line in `build.gradle.kts`. It's there for the examples app's **Code** button.
- Build the screen in the app's own design. Don't copy `kotlin/ui`, which is the examples' own look.
- Users type their merchant credentials only inside Transact. Don't build fields for them in the app.

## Check your work

- `./gradlew :kotlin-session-manage:assembleDebug` from the `examples` folder builds this example. `./gradlew :app:installDebug` installs the examples app, which opens it from its list.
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
