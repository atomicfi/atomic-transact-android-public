import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.kotlin.android)
}

android {
  namespace = "financial.atomic.examples.kotlin.present.paymentswitch"
  compileSdk = 36

  defaultConfig { minSdk = 23 }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies {
  implementation(libs.transact)

  // The view model keeps its events in a Compose state list.
  implementation(platform(libs.compose.bom))
  implementation(libs.compose.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.ktx)
}
