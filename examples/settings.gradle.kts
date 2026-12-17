pluginManagement {
  repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
  }
}

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "transact-examples"

// `app` lists the TransactSession examples and opens each one. Each example is a library, one per
// product, API and language. The Transact.present examples are code only, and `app` doesn't include
// them.
val apps =
    mapOf(
        "app" to "app",
        "kotlin-session-deposit" to "kotlin/session/deposit",
        "kotlin-session-switch" to "kotlin/session/switch",
        "kotlin-session-manage" to "kotlin/session/manage",
        "kotlin-present-deposit" to "kotlin/present/deposit",
        "kotlin-present-switch" to "kotlin/present/switch",
        "kotlin-present-manage" to "kotlin/present/manage",
        "java-present-deposit" to "java/present/deposit",
        "java-present-switch" to "java/present/switch",
        "java-present-manage" to "java/present/manage",
        "kotlin-native-payments-hub" to "kotlin/native-payments-hub",
        // Atomic's marketing look, which the examples share. It holds no SDK code.
        "kotlin-ui" to "kotlin/ui",
    )

apps.forEach { (name, dir) ->
  include(":$name")
  project(":$name").projectDir = file(dir)
}
