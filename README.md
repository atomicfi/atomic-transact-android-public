# Atomic Transact Android SDK

This repository has the release notes and example apps for the Atomic Transact Android SDK. The SDK itself isn't developed here.

Add the SDK from [Maven Central](https://central.sonatype.com/artifact/financial.atomic/transact):

```kotlin
dependencies {
  implementation("financial.atomic:transact:<version>")
}
```

Each [release](https://github.com/atomicfi/atomic-transact-android-public/releases) lists the Kotlin, Android Gradle Plugin and compile SDK versions it needs.

## Docs

Atomic's docs are at [docs.atomicfi.com](https://docs.atomicfi.com). The Android setup is in the [UserLink](https://docs.atomicfi.com/reference/transact-sdk#libraries__android) and [PayLink](https://docs.atomicfi.com/paylink/reference/transact-sdk#libraries__android) SDK references, which also list every parameter and event.

## Example apps

[`examples/`](examples/) is one app with an example for each product: Deposit, Switch and Manage, each with `TransactSession`, and with `Transact.present` in Kotlin and in Java as code only, and a Payments Hub built into the app's own screens. It builds against the SDK version of the release this repository was last updated with. The [examples README](examples/README.md) says what each example shows and how to run them.

## AI coding tools

[`AGENTS.md`](AGENTS.md) and an `AGENTS.md` in each example tell coding agents, such as Claude Code, Codex, Cursor and GitHub Copilot, how each flow works and which docs to read. The docs list every page for language models at https://docs.atomicfi.com/llms.txt.

## Bugs and questions

See [CONTRIBUTING.md](CONTRIBUTING.md).
