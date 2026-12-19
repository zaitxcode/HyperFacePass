import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val signingProps = Properties().apply {
    val file = rootProject.file("signing.properties")
    if (file.exists()) load(file.inputStream())
}

android {
    namespace = "com.zaitxcode.hyperfacepass"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.zaitxcode.hyperfacepass"
        minSdk = 35
        targetSdk = 37
        versionCode = 1
        versionName = "1.0-alpha01"

    }

    signingConfigs {
        create("release") {
            storeFile = file(signingProps.getProperty("storeFile", "release.jks"))
            storePassword = signingProps.getProperty("storePassword", "")
            keyAlias = signingProps.getProperty("keyAlias", "")
            keyPassword = signingProps.getProperty("keyPassword", "")
        }
    }

    buildTypes {
        release {
            // Only apply signing config if keystore exists (CI provides it via secrets)
            // For local builds without signing.properties, build unsigned APK
            if (rootProject.file("signing.properties").exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    compileOnly("io.github.libxposed:api:102.0.0")
}
