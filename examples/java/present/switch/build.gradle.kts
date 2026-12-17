plugins { alias(libs.plugins.android.library) }

android {
  namespace = "financial.atomic.examples.java.present.paymentswitch"
  compileSdk = 36

  defaultConfig { minSdk = 23 }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

dependencies {
  implementation(libs.transact)

  // The view model keeps its events in LiveData.
  implementation(libs.androidx.lifecycle.viewmodel)
  implementation(libs.androidx.lifecycle.livedata)
}
