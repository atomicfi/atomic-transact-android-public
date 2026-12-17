# Agent guide: Transact Android SDK examples

This folder is one Gradle build of an Android app, `app`, that lists the examples and opens each one. Each example is a library module, and shows one Atomic product with the Transact Android SDK, `financial.atomic:transact` on Maven Central. Each example's `AGENTS.md` has the rules for its flow, so read the one for the product you're integrating.

| Product | `TransactSession` | `Transact.present`, code only | Java `Transact.present`, code only |
|---|---|---|---|
| Deposit: switch direct deposit (UserLink) | `kotlin/session/deposit` | `kotlin/present/deposit` | `java/present/deposit` |
| Switch: change the card on file at a merchant (PayLink) | `kotlin/session/switch` | `kotlin/present/switch` | `java/present/switch` |
| Manage: Transact's Payments Hub (PayLink) | `kotlin/session/manage` | `kotlin/present/manage` | `java/present/manage` |
| Payments Hub in the app's own screens (PayLink) | `kotlin/native-payments-hub` | | |

`app` runs only the `TransactSession` examples. The `Transact.present` examples are code only.

`kotlin/ui` holds the look the examples share, including the Activity log, the Code sheet and the Create token sheet, and has no SDK code.

The Atomic API screen in `app/src/main/java/financial/atomic/examples/api`, and `CreateAccessToken.kt` and `CreateTokenSheet.kt` in `kotlin/ui`, are a testing tool. They call `POST /access-token` from the device with keys the developer types, in place of the app's server. Never copy them into an app.

## Rules for every product

- The app's server creates a public token for each user with `POST /access-token` and the Atomic API key and secret. The app gets only the public token. Never put the key or secret in an app.
- Scope follows the product: `Config.Scope.USER_LINK` for Deposit, and `Config.Scope.PAY_LINK` for Switch, Manage and the Payments Hub.
- Leave `environment` at its default. The SDK picks sandbox or production from the public token.
- Use `TransactSession` for new Kotlin code. Java code uses `Transact.present` with a `TransactBroadcastReceiver` for now, and so does Kotlin code that already does. Java builds its `Config` with `Config.builder`, as the `java/present` examples do.
- Users type payroll and merchant credentials, passwords and one-time codes only inside Transact. Don't collect them in the app.
- The **Examples** button in each example goes back to `app`'s list. Leave it out when you copy a flow.
- Client events say what the user did in Transact. The server confirms results from Atomic's webhooks or API.

## Build and test

- `./gradlew assembleDebug` in this folder builds every example and `app`, and `./gradlew :app:installDebug` installs `app`. `gradle/libs.versions.toml` pins the SDK version they compile against. Where a docs snippet names a class or parameter differently, trust this code for that version.
- In sandbox, sign in to any company as `test-good` with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start. For Manage and the Payments Hub, connect Mocky Subscription. Switch accepts only Basis Theory's test cards.

## Docs

https://docs.atomicfi.com/llms.txt lists every page. Add `.md` to a docs URL for the page as Markdown.

- UserLink SDK reference: https://docs.atomicfi.com/reference/transact-sdk
- PayLink SDK reference: https://docs.atomicfi.com/paylink/reference/transact-sdk
- UserLink API reference: https://docs.atomicfi.com/reference/api
- PayLink API reference: https://docs.atomicfi.com/paylink/reference/api
- Webhooks: https://docs.atomicfi.com/reference/webhooks and https://docs.atomicfi.com/paylink/reference/webhooks
