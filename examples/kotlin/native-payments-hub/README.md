# Payments Hub in your own screens

Builds a Payments Hub into your app's own screens with `TransactSession`. It runs the whole flow: create a token, connect an account, read the user's accounts, and act on them. Transact opens only when the user has to sign in or choose something.

[`PaymentsHubViewModel.kt`](src/main/java/financial/atomic/examples/kotlin/nativepaymentshub/PaymentsHubViewModel.kt) has all the SDK code, one method per step:

1. `start()` creates a `TransactSession` with a public token from your server.
2. `search()` finds companies with `apiClient.searchCompanies`. Before the user types, the connect screen shows Atomic's three test merchants, found by searching for "Mocky".
3. `connect()` presents Transact at the company's sign-in page, with a present task and a `LOGIN_COMPANY` deeplink.
4. `refresh()` reads accounts with `apiClient.getAccounts`, and polls while an account is processing an action. If a read fails while an action is running, it keeps trying and waits longer each time.
5. `run()` starts an action. When `Action.canInitViaApi` is true it reads the account again and calls `apiClient.executeAction`. Otherwise it presents the action in Transact.

The screens follow the web Payments Hub, in Atomic's marketing look:

- `AccountsScreen.kt` is the dashboard. It shows what's due in the next 30 days, the accounts that need linking again, the user's expenses and an activity log. Before the user has any accounts, it offers Atomic's test merchants. The **Add expenses** button floats at the bottom right and shrinks to its icon once the list scrolls. After the user connects a merchant, the app comes back here when Transact closes, and reads accounts again with the pull-to-refresh spinner showing. An aggregator such as Mocky Aggregator bills for other companies, which the web Payments Hub calls sub-subscriptions. The dashboard lists the ones due within a year under a **Through Mocky Aggregator** header, which opens the aggregator's page.
- `ConnectScreen.kt` finds a merchant: the test merchants as tiles, search results as you type, and a panel of test credentials. The tapped merchant shows a spinner until Transact opens.
- `AccountDetailScreen.kt` shows one account: the bill and when it's due, its actions, the payment method, the plan, orders and payment history. Pause, Cancel and Disconnect ask in a bottom sheet first. Once the user starts an action, the account shows Refreshing until a fresh read comes back, then In progress while the action runs. Its actions stay off the whole time. An aggregator's page lists its subscriptions instead of one bill. Each subscription opens as an account of its own, with a link back to the aggregator. Its actions run on the aggregator's account, so starting one turns off the actions on all of the aggregator's subscriptions until it updates.
- `StartScreen.kt` takes a token. `MainActivity.kt` switches between the screens with a short fade and slide, and `Components.kt` holds the pieces the screens share. The colors, header and cards come from [`kotlin/ui`](../ui), which all the examples share. The **Examples** button in each header goes back to the examples app's list.

Logos load from `branding.logo.url` with [Coil](https://coil-kt.github.io/coil/), on `branding.logo.backgroundColor`, as the web Payments Hub draws them. A company with no logo shows its initial.

![The native Payments Hub flow. Create a session, connect test merchants in Transact, then see the bills on the dashboard, open one and run its actions. Connect searches for merchants, and a subscription billed through an aggregator has its own page.](docs/flow.webp)

## Run it

1. Run the `app` run configuration, or `./gradlew :app:installDebug` from the `examples` folder.
2. Tap **Create token**, pick **Payments Hub**, type your sandbox keys and tap **Execute**, then **Use this token in the examples**. Or paste a public token at the top of the list. Or tap **Create a Payments Hub token** on the start screen and type your keys there.
3. Pick **Native Payments Hub** and tap **Create session**.
4. Tap **Add expenses**, choose Mocky Subscription and sign in as `test-good` with any password. The app goes back to your expenses.
5. Open the account and try its actions, such as **Cancel**.
6. To see sub-subscriptions, connect Mocky Aggregator the same way.

The connect screen's **Test merchants and credentials** panel lists the other test usernames, which start an account paused, cancelled or failing. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start.

Accounts you connect stay with the token's `identifier`. The app makes a new identifier each time it starts, so a token created after a restart starts over.

`apiClient` is for Kotlin only for now, because its methods are suspend functions.

## Docs

- [Manage implementation guide](https://docs.atomicfi.com/products/manage/implementation)
- [Connect accounts](https://docs.atomicfi.com/paylink/guides/connect-accounts)
- [Execute actions](https://docs.atomicfi.com/paylink/guides/execute-actions), including [through the API](https://docs.atomicfi.com/paylink/guides/execute-actions#taking-an-action__execute-via-the-api)
- [PayLink API reference](https://docs.atomicfi.com/paylink/reference/api): [Company Search](https://docs.atomicfi.com/paylink/reference/api#company__company-search) and [Get Accounts](https://docs.atomicfi.com/paylink/reference/api#accounts__get-accounts) return what `apiClient` reads
- [Glossary](https://docs.atomicfi.com/paylink/reference/glossary): accounts, bills, plans, suggestions and each action type
- [Test merchants](https://docs.atomicfi.com/paylink/guides/test-merchants)
