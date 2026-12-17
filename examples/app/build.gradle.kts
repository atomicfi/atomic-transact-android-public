import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.android)
  alias(libs.plugins.kotlin.compose)
}

android {
  namespace = "financial.atomic.examples"
  compileSdk = 36

  defaultConfig {
    applicationId = "financial.atomic.examples"
    minSdk = 23
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"
    buildConfigField("String", "TRANSACT_VERSION", "\"${libs.versions.transact.get()}\"")
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies {
  implementation(project(":kotlin-session-deposit"))
  implementation(project(":kotlin-session-switch"))
  implementation(project(":kotlin-session-manage"))
  implementation(project(":kotlin-native-payments-hub"))

  implementation(project(":kotlin-ui"))
  implementation(platform(libs.compose.bom))
  implementation(libs.compose.material3)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.lifecycle.viewmodel.ktx)
}
