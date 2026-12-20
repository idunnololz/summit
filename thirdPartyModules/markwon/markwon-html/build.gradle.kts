plugins {
  id("com.android.library")
}

android {
  namespace = "io.noties.markwon.html"
  compileSdk = 37

  defaultConfig {
    minSdk = 23
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
  }
  kotlin {
    jvmToolchain(21)
  }
}

dependencies {
  api(project(":thirdPartyModules:markwon:markwon-core"))
  implementation(libs.annotation)
  implementation(libs.commonmark)
  compileOnly(libs.commonmark.strikethrough)
  testImplementation(libs.ixjava)
  testImplementation(libs.junit4)
  testImplementation(libs.robolectric)
}
