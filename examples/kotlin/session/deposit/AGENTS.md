# Agent guide: Deposit with TransactSession

This app opens Atomic Transact so a user can switch their direct deposit, with the Transact Android SDK's `TransactSession`.

The SDK code is in `src/main/java/financial/atomic/examples/kotlin/session/deposit/DepositViewModel.kt`. `MainActivity.kt` shows `LaunchScreen` from `kotlin/ui`, the look the examples share. It has no SDK code.

## When you copy this flow into an app

- Get the public token from the app's server, which calls `POST /access-token` with the Atomic API key and secret. Never put the key or secret in the app, and never call `/access-token` from it.
- A Deposit token needs the user's bank `accounts` as well as their `identifier`, unless the app's server sends them later in the just-in-time flow (https://docs.atomicfi.com/guides/jit-flow).
- Deposit is a UserLink product: present it with `Config.Scope.USER_LINK` and `Config.Task(product = Config.Product.DEPOSIT)`.
- Leave `environment` at its default. The SDK picks sandbox or production from the public token.
- Set the session's callbacks before calling `present`. They run on the main thread, and task status updates can arrive after `onCompletion`.
- Point the callbacks at a ViewModel, not an Activity. A presentation holds its session, and whatever the callbacks capture, until cleanup.
- Confirm the switch on the server from the `task-status-updated` webhook. Client events say what the user did in Transact.
- Leave out `onExamples` and the **Examples** button. They go back to the examples app's list.
- `log` and `ActivityLog` fill this app's Activity section. In an app, handle each callback the way the app needs.
- Leave out the `assets.srcDir` line in `build.gradle.kts`. It's there for the examples app's **Code** button.
- Build the screen in the app's own design. Don't copy `kotlin/ui`, which is the examples' own look.
- Users type their payroll credentials only inside Transact. Don't build fields for them in the app.

## Check your work

- `./gradlew :kotlin-session-deposit:assembleDebug` from the `examples` folder builds this example. `./gradlew :app:installDebug` installs the examples app, which opens it from its list.
- In sandbox, sign in to any payroll provider as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

## Docs

Add `.md` to a docs URL for the page as Markdown. https://docs.atomicfi.com/llms.txt lists every page.

- https://docs.atomicfi.com/products/deposit/implementation
- https://docs.atomicfi.com/reference/transact-sdk: parameters, events and test users
- https://docs.atomicfi.com/guides/transact-events
- https://docs.atomicfi.com/reference/webhooks

`gradle/libs.versions.toml` in the `examples` folder pins the SDK version this code compiles against. Where a docs snippet names a class or parameter differently, trust this code for that version.
