plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

val yandexAppOpenAdUnitId =
    providers.gradleProperty("YANDEX_APP_OPEN_AD_UNIT_ID").orNull?.takeIf { it.isNotBlank() }
        ?: providers.environmentVariable("YANDEX_APP_OPEN_AD_UNIT_ID").orNull?.takeIf { it.isNotBlank() }
        ?: "R-M-20648571-2"

val yandexBannerAdUnitId =
    providers.gradleProperty("YANDEX_BANNER_AD_UNIT_ID").orNull?.takeIf { it.isNotBlank() }
        ?: providers.environmentVariable("YANDEX_BANNER_AD_UNIT_ID").orNull?.takeIf { it.isNotBlank() }
        ?: "R-M-20648571-1"

val releaseStoreFile = providers.environmentVariable("RELEASE_STORE_FILE").orNull
val releaseStorePassword = providers.environmentVariable("RELEASE_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("RELEASE_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("RELEASE_KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(
    releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword
).all { !it.isNullOrBlank() }

android {
    namespace = "com.simak.voenapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.simak.voenapp"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storeType = "JKS"
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "YANDEX_APP_OPEN_AD_UNIT_ID", "\"demo-appopenad-yandex\"")
            buildConfigField("String", "YANDEX_BANNER_AD_UNIT_ID", "\"demo-banner-yandex\"")
            buildConfigField("boolean", "YANDEX_ADS_ENABLED", "true")
        }
        release {
            isMinifyEnabled = false
            buildConfigField(
                "String",
                "YANDEX_APP_OPEN_AD_UNIT_ID",
                "\"${yandexAppOpenAdUnitId}\""
            )
            buildConfigField(
                "String",
                "YANDEX_BANNER_AD_UNIT_ID",
                "\"${yandexBannerAdUnitId}\""
            )
            buildConfigField(
                "boolean",
                "YANDEX_ADS_ENABLED",
                (yandexAppOpenAdUnitId.isNotBlank() && yandexBannerAdUnitId.isNotBlank()).toString()
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("org.json:json:20260814")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.yandex.mobileads)
    implementation(libs.yandex.mobileads.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
}
