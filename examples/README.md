# Example apps

One Android app with an example of each Atomic product and the Transact Android SDK. Its first screen lists the examples, and each one opens as its own app, with an **Examples** button that goes back to the list. Each example is its own module, and its view model has the SDK code. [`kotlin/ui`](kotlin/ui) holds the look they share, in Atomic's marketing style, and no SDK code.

The SDK opens Transact in two ways, and each product has a Kotlin example for both, plus a `Transact.present` example in Java. The examples app runs the `TransactSession` ones. The `Transact.present` ones are code to read, and the app doesn't include them.

- `TransactSession` holds the token and callbacks. `onDataRequest` returns the data Transact asks for, and `apiClient` reads Payments Hub data for your own screens. Use it for new Kotlin code.
- `Transact.present` with a `TransactBroadcastReceiver` is the original API. It keeps working, and Java apps use it for now. The Java examples build their `Config` with `Config.builder`. You can move one flow at a time to a session.

| Product | `TransactSession` | `Transact.present`, code only | Java `Transact.present`, code only | Guide |
|---|---|---|---|---|
| Deposit: switch a user's direct deposit | [`kotlin/session/deposit`](kotlin/session/deposit) | [`kotlin/present/deposit`](kotlin/present/deposit) | [`java/present/deposit`](java/present/deposit) | [Deposit](https://docs.atomicfi.com/products/deposit/implementation) |
| Switch: change the card a user pays a merchant with | [`kotlin/session/switch`](kotlin/session/switch) | [`kotlin/present/switch`](kotlin/present/switch) | [`java/present/switch`](java/present/switch) | [Switch](https://docs.atomicfi.com/products/switch/implementation) |
| Manage: Transact's Payments Hub, where users connect and manage their bills | [`kotlin/session/manage`](kotlin/session/manage) | [`kotlin/present/manage`](kotlin/present/manage) | [`java/present/manage`](java/present/manage) | [Payments Hub](https://docs.atomicfi.com/products/manage/payments-hub) |
| Payments Hub in your own screens | [`kotlin/native-payments-hub`](kotlin/native-payments-hub) | | | [Manage](https://docs.atomicfi.com/products/manage/implementation) |

The **Create token** button under the token field opens a screen that makes the API call your server makes, so you can create a token for each product without a server.

## Run the examples

You need Android Studio, or JDK 17 and the Android SDK, plus an emulator or a device.

1. Open this `examples` folder in Android Studio.
2. Run the `app` run configuration. From a terminal, run `./gradlew :app:installDebug` instead.
3. Tap **Create token** to create a public token, or paste one at the top of the list. Every example starts with it, and a token you change in one example changes in the others too.
4. Pick an example and tap its button, such as **Start Deposit Switch**, or **Create session** in the native Payments Hub.

Each Deposit, Switch and Manage example logs every callback in its **Activity** section. Tap an event to see what its callback received. The **Code** button on the token card shows the code that button runs, step by step, with when each callback last ran.

## Get a public token

Your server creates a public token for each user by calling [Create Access Token](https://docs.atomicfi.com/paylink/reference/api#access-token__create-access-token) with your API key and secret, and sends the app only the public token. Never put your API key or secret in an app.

To try the examples without a server, tap **Create token** under the token field. It opens a screen that works like an API reference you can run:

1. Pick a product. That fills in a request body that works in sandbox. A Deposit token carries the bank `accounts` the deposit goes to, and a Switch token carries the user's `identity`. Manage and the native Payments Hub need only an `identifier`.
2. Pick **Sandbox** or **Production**, and type your API key and secret from the [Atomic Console](https://console.atomicfi.com/settings/credentials). The app keeps them in memory until it closes.
3. Change the body in the form, or switch to **JSON** to edit it as text and see every field. The form adds optional fields, such as `tokenLifetime`, and more accounts.
4. Tap **Execute** to see Atomic's response and which examples the token works with, then **Use this token in the examples**.

![Create a token from the examples list. Create token opens the Atomic API screen, which picks a product, edits the body as a form or JSON, shows the curl, executes the request and gives the token to every example.](docs/token-from-list.webp)

Each example's token card also has a **Create a token** row, such as **Create a Deposit token**. It opens a sheet that sends the example's body with your keys and puts the new token in the field. Tap **See response** on the message that follows to see what Atomic returned, or **Edit in Atomic API** in the sheet to change the body first.

![Create a token inside an example. The Deposit example's Create token sheet makes a Deposit token and fills it in. See response and Edit in Atomic API open the Atomic API screen, which sends the token back to Deposit.](docs/token-in-example.webp)

Each example checks a token from **Create token** for what its product needs: bank `accounts` for Deposit, and the user's `identity` for Switch. If the token doesn't have it, the example says so and turns off its button. A pasted token isn't checked, because a public token doesn't show what was in its request.

Tap **curl** to copy the same request for your server. The screen's code is in [`app/src/main/java/financial/atomic/examples/api`](app/src/main/java/financial/atomic/examples/api), and the request and the sheet are in [`kotlin/ui`](kotlin/ui). They're for testing, so don't copy them into your app.

The examples don't ask for an environment. The SDK picks sandbox or production from the token.

## Test in sandbox

- Sign in to any company as `test-good`, with any password. On a TrueAuth sign-in, type `test-good` with no password, then wait a moment so the test flow can start. The [UserLink](https://docs.atomicfi.com/reference/transact-sdk#testing) and [PayLink](https://docs.atomicfi.com/paylink/reference/transact-sdk#testing) SDK references list the other test users and what they do.
- For Manage and the native Payments Hub, connect Mocky Subscription. [Test merchants](https://docs.atomicfi.com/paylink/guides/test-merchants) explains its states and how to reset it.
- Switch accepts only Basis Theory's test cards in sandbox. The Switch examples send `5100000000000008`.

## Use the examples with an AI coding tool

Each example has an `AGENTS.md` for coding agents such as Claude Code, Codex, Cursor and GitHub Copilot. It says which file has the SDK code, what to keep when you copy the flow into your app, and which docs to read. [`AGENTS.md`](AGENTS.md) in this folder lists them all and the rules every product shares.

Atomic's docs list every page for language models at https://docs.atomicfi.com/llms.txt. Add `.md` to a docs URL for the page as Markdown.
