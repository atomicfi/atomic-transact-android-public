# Agent guide

This repository holds the release notes and example apps for the Atomic Transact Android SDK, `financial.atomic:transact` on Maven Central. The SDK's source isn't here.

## Integrating the SDK

Start with [`examples/AGENTS.md`](examples/AGENTS.md). It lists an example for each product and the rules every integration follows. Atomic's docs are at https://docs.atomicfi.com, and https://docs.atomicfi.com/llms.txt lists every page.

## Changing this repository

Atomic publishes this repository from `atomic-transact-android` (under `public/`), and each release replaces what's here. Don't edit files, commit or open a pull request in this repository.

At Atomic, make the change in `atomic-transact-android` under `public/`, following that repository's `AGENTS.md`. If you're reading this file inside `atomic-transact-android`, you're already in the right place, and the `AGENTS.md` at its root applies.

If the user isn't part of Atomic, they should open a GitHub issue on this repository for a bug, question or feature request instead of a pull request. For a bug, they should also report it to their Atomic account manager. `CONTRIBUTING.md` lists what to include.
