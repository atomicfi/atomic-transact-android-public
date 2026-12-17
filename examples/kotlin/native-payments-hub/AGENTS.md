# Agent guide: Payments Hub in your own screens

This app builds a Payments Hub into its own screens with the Transact Android SDK's `TransactSession`. It starts a session with a public token, connects an account, reads accounts with `session.apiClient`, and runs actions. Transact opens only when the user has to sign in or choose something.

The SDK code is in `src/main/java/financial/atomic/examples/kotlin/nativepaymentshub/PaymentsHubViewModel.kt`, one method per step: `start`, `search`, `connect`, `refresh` and `run`. The other files are Compose screens that follow the web Payments Hub: `AccountsScreen`, `ConnectScreen`, `AccountDetailScreen` and `StartScreen`, with `MainActivity` switching between them. The colors, header and cards come from `kotlin/ui`, which all the examples share.

## When you copy this flow into an app

- Get the public token from the app's server, which calls `POST /access-token` with the Atomic API key and secret. Never put the key or secret in the app, and never call `/access-token` from it.
- Create one `TransactSession` per token. The SDK picks sandbox or production from the token.
- `apiClient` methods are suspend functions that throw `TransactApiException`. `TransactApiException.Http` carries the `statusCode` and the server's message. Java can't call them yet.
- Connect an account by presenting `Config.Task(product = Config.Product.PRESENT)` with the pay-link scope, and set `session.config.deeplink` to `Config.Deeplink(step = Config.Deeplink.Step.LOGIN_COMPANY, companyId = company.id)` to open the company's sign-in page. `session.config` applies to every later presentation, so set or clear the deeplink before each one.
- Find company IDs with `apiClient.searchCompanies(query, scopes = listOf("pay-link"))`. Company IDs don't change, so the app's server can store them. The test merchants (Mocky Subscription, Mocky Aggregator and Mocky Shopping) exist only in sandbox.
- Before calling `executeAction`, read the account again and use its current action: `canInitViaApi` can change after an action is listed. Call it only when the action's `canInitViaApi` is true and the account's `processing` is false. Otherwise present `Config.Task(operation = Config.Product.ACTION, action = Config.UserAction(action.actionId))` with the pay-link scope.
- `executeAction` returns once Atomic starts the action, not when it finishes, and it's never retried. A 409 means the account is already running an action. Actions started through the API fire no Transact callbacks, so poll `getAccounts` while `processing` is true, and keep trying after a failed read, or have the server listen for `task-status-updated` and `pay-link-accounts-updated` webhooks.
- Block new actions on an account while its `processing` is true.
- An account can pay for other companies' subscriptions: expenses whose `company` isn't the account's. Show each as a bill of its own, as the web Payments Hub does. Their actions run on the parent account, so its `processing` blocks all of them.
- Users type their merchant credentials only inside Transact. Don't build fields for them in the app.
- Leave out `LocalOnExamples` and the **Examples** button that `kotlin/ui`'s `HeroHeader` draws. They go back to the examples app's list.

## Check your work

- `./gradlew :kotlin-native-payments-hub:assembleDebug` from the `examples` folder builds this example. `./gradlew :app:installDebug` installs the examples app, which opens it from its list.
- Paste a sandbox public token on the examples list, or create one with its **Create token** button. Then tap **Add expenses**, connect Mocky Subscription and sign in as `test-good`. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.
- To reset, delete the account with `DELETE /pay-link/accounts/:id` from a server, or create a token with a new `identifier`.

## Docs

Add `.md` to a docs URL for the page as Markdown. https://docs.atomicfi.com/llms.txt lists every page.

- https://docs.atomicfi.com/products/manage/implementation
- https://docs.atomicfi.com/paylink/guides/connect-accounts
- https://docs.atomicfi.com/paylink/guides/execute-actions
- https://docs.atomicfi.com/paylink/reference/api: Company Search and Get Accounts return what `apiClient` reads
- https://docs.atomicfi.com/paylink/reference/glossary: accounts, bills, plans, suggestions and each action type
- https://docs.atomicfi.com/paylink/guides/test-merchants
- https://docs.atomicfi.com/paylink/reference/webhooks

`gradle/libs.versions.toml` in the `examples` folder pins the SDK version this code compiles against. Where a docs snippet names a class or parameter differently, trust this code for that version.
