import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Release signing lives OUTSIDE the repository: ~/keystores/ballooncrush/keystore.properties
// Keys: storeFile, storePassword, keyAlias, keyPassword
val signingPropsFile = File(System.getProperty("user.home"), "keystores/ballooncrush/keystore.properties")
val signingProps = Properties().apply { if (signingPropsFile.exists()) signingPropsFile.inputStream().use { load(it) } }

// AdMob IDs: Games/ads.json, entry "com.mk.balloonCrush".
@Suppress("UNCHECKED_CAST")
val adIds = ((groovy.json.JsonSlurper().parse(rootDir.resolve("../ads.json")) as Map<String, Any>)["games"]
    as Map<String, Map<String, Any>>).getValue("com.mk.balloonCrush")
fun ad(key: String) = adIds.getValue(key) as String

android {
    namespace = "com.mk.balloonCrush"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mk.balloonCrush" // must never change: this is the app on Google Play
        minSdk = 24
        targetSdk = 36
        versionCode = 10 // Play already has 9
        versionName = "10.0"
    }

    signingConfigs {
        if (signingProps.getProperty("storeFile") != null) {
            create("release") {
                storeFile = File(signingProps.getProperty("storeFile"))
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias")
                keyPassword = signingProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            // Google's official test IDs: never use the real ones while testing.
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "AD_INTERSTITIAL", "\"ca-app-pub-3940256099942544/1033173712\"")
            buildConfigField("String", "AD_REWARDED", "\"ca-app-pub-3940256099942544/5224354917\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
            // AdMob app Balloon Pop; "new_banner", "new_Interstitial", "new_Rewarded" units (v8).
            // IDs from Games/ads.json (this app's entry). The app also downloads that file, so unit IDs change without a release.
            manifestPlaceholders["admobAppId"] = ad("appId")
            buildConfigField("String", "AD_INTERSTITIAL", "\"${ad("interstitial")}\"")
            buildConfigField("String", "AD_REWARDED", "\"${ad("rewarded")}\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    androidResources { localeFilters += listOf("en") }
    lint { disable += listOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion") }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")   // dialogs of Promo.kt
    implementation(libs.play.services.ads)
    testImplementation(libs.junit)
}
