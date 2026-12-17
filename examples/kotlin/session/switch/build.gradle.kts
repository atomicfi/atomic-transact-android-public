import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.kotlin.android)
  alias(libs.plugins.kotlin.compose)
}

android {
  namespace = "financial.atomic.examples.kotlin.session.paymentswitch"
  compileSdk = 36

  defaultConfig { minSdk = 23 }

  // The examples app's Code button shows this module's source. Your app won't need this.
  sourceSets["main"].assets.srcDir("src/main/java")

  buildFeatures { compose = true }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies {
  implementation(libs.transact)

  implementation(project(":kotlin-ui"))
  implementation(platform(libs.compose.bom))
  implementation(libs.compose.material3)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.lifecycle.viewmodel.ktx)
}
