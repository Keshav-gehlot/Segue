// realme Buds control protocol, from RealBuds (GPL-3.0). See README.md and LICENSE in this folder.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.realbuds.proto"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }
    defaultConfig { minSdk = 31 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api(libs.kotlinx.coroutines.android)
}
