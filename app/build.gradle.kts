plugins {
    id("com.android.application")
}

android {
    namespace = "com.sfreedom.budsmanager"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sfreedom.budsmanager"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0"
    }
}