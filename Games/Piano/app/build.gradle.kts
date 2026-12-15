import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Release signing lives OUTSIDE the repository: ~/keystores/pianoplay/keystore.properties
val signingPropsFile = File(System.getProperty("user.home"), "keystores/pianoplay/keystore.properties")
val signingProps = Properties().apply { if (signingPropsFile.exists()) signingPropsFile.inputStream().use { load(it) } }

android {
    namespace = "com.mk.piano"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mk.piano" // must never change: this is the app on Google Play
        minSdk = 24
        targetSdk = 36
        versionCode = 5 // Play already has 4
        versionName = "5.0"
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
            buildConfigField("String", "AD_BANNER", "\"ca-app-pub-3940256099942544/9214589741\"")
            buildConfigField("String", "AD_INTERSTITIAL", "\"ca-app-pub-3940256099942544/1033173712\"")
            buildConfigField("String", "AD_REWARDED", "\"ca-app-pub-3940256099942544/5224354917\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release")
            // AdMob app "Piano Play"
            manifestPlaceholders["admobAppId"] = "ca-app-pub-6850862418034067~4107291633"
            buildConfigField("String", "AD_BANNER", "\"ca-app-pub-6850862418034067/8285408431\"")
            buildConfigField("String", "AD_INTERSTITIAL", "\"ca-app-pub-6850862418034067/8118688838\"")
            buildConfigField("String", "AD_REWARDED", "\"ca-app-pub-6850862418034067/9699993984\"") // "new_Rewarded"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true; buildConfig = true }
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
    implementation(libs.play.services.ads)
    testImplementation(libs.junit)
}
