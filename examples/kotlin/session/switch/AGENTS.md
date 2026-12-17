# Agent guide: Switch with TransactSession

This app opens Atomic Transact so a user can change the card they pay a merchant with, with the Transact Android SDK's `TransactSession`.

The SDK code is in `src/main/java/financial/atomic/examples/kotlin/session/paymentswitch/SwitchViewModel.kt`. `MainActivity.kt` shows `LaunchScreen` from `kotlin/ui`, the look the examples share. It has no SDK code.

## When you copy this flow into an app

- Get the public token from the app's server, which calls `POST /access-token` with the Atomic API key and secret. Never put the key or secret in the app, and never call `/access-token` from it.
- A Switch token needs the user's `identity` and their `cards` or `accounts`. A request with card data goes to `sandbox-pci.atomicfi.com` or `pci.atomicfi.com`, not the regular API host.
- Switch is a PayLink product: present it with `Config.Scope.PAY_LINK` and `Config.Task(product = Config.Product.SWITCH)`.
- Leave `environment` at its default. The SDK picks sandbox or production from the public token.
- Set the session's callbacks before calling `present`. They run on the main thread, and task status updates can arrive after `onCompletion`.
- Point the callbacks at a ViewModel, not an Activity. A presentation holds its session, and whatever the callbacks capture, until cleanup.
- `onDataRequest` is a suspend function: fetch the card from the app's server inside it and return it. Return null when the server sends the card with `PUT /user` instead.
- Replace the hardcoded sandbox card with the user's card from the app's server. Never keep a card number in the app's code. Sandbox accepts only Basis Theory's test cards, such as `5100000000000008`.
- Confirm the switch on the server from the `task-status-updated` webhook.
- Leave out `onExamples` and the **Examples** button. They go back to the examples app's list.
- `log` and `ActivityLog` fill this app's Activity section. In an app, handle each callback the way the app needs.
- Leave out the `assets.srcDir` line in `build.gradle.kts`. It's there for the examples app's **Code** button.
- Build the screen in the app's own design. Don't copy `kotlin/ui`, which is the examples' own look.
- Users type their merchant credentials only inside Transact. Don't build fields for them in the app.

## Check your work

- `./gradlew :kotlin-session-switch:assembleDebug` from the `examples` folder builds this example. `./gradlew :app:installDebug` installs the examples app, which opens it from its list.
- In sandbox, sign in to any merchant as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

## Docs

Add `.md` to a docs URL for the page as Markdown. https://docs.atomicfi.com/llms.txt lists every page.

- https://docs.atomicfi.com/products/switch/implementation
- https://docs.atomicfi.com/paylink/guides/jit-flow: answering the request for the card
- https://docs.atomicfi.com/paylink/reference/transact-sdk: parameters, events, test users and test cards
- https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token
- https://docs.atomicfi.com/paylink/reference/webhooks

`gradle/libs.versions.toml` in the `examples` folder pins the SDK version this code compiles against. Where a docs snippet names a class or parameter differently, trust this code for that version.
