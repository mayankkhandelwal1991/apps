import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val appKey = "solarsystemexplorer"
val home = System.getProperty("user.home")

// Release signing: keystore + passwords live OUTSIDE the repository (~/keystores/solarsystemexplorer/keystore.properties).
// Keys: storeFile, storePassword, keyAlias, keyPassword
val signingPropsFile = File(System.getenv("SOLARSYSTEMEXPLORER_SIGNING_PROPS") ?: "$home/keystores/$appKey/keystore.properties")
val signingProps = Properties().apply { if (signingPropsFile.exists()) signingPropsFile.inputStream().use { load(it) } }

// AdMob: real IDs live OUTSIDE the repository (~/keystores/solarsystemexplorer/admob.properties, see admob/README.md).
// Without that file every build uses Google's official test IDs, which never earn and are safe to click.
val admobProps = Properties().apply {
    val f = File("$home/keystores/$appKey/admob.properties")
    // One AdMob app shared by all the games; a per-game file, if present, wins.
    val shared = File("$home/keystores/games/admob.properties")
    (if (f.exists()) f else shared).takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
fun ad(key: String, test: String) = admobProps.getProperty(key) ?: test

android {
    namespace = "com.mayank.solarsystemexplorer"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mayank.solarsystemexplorer"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["admobAppId"] = ad("appId", "ca-app-pub-3940256099942544~3347511713")
        buildConfigField("String", "AD_BANNER", "\"${ad("banner", "ca-app-pub-3940256099942544/9214589741")}\"")
        buildConfigField("String", "AD_INTERSTITIAL", "\"${ad("interstitial", "ca-app-pub-3940256099942544/1033173712")}\"")
        buildConfigField("String", "AD_REWARDED", "\"${ad("rewarded", "ca-app-pub-3940256099942544/5224354917")}\"")
        buildConfigField("boolean", "ADS_LIVE", "${admobProps.getProperty("appId") != null}")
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
            versionNameSuffix = "-debug"
            // Debug builds always show test ads, even when the real IDs file exists.
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "AD_BANNER", "\"ca-app-pub-3940256099942544/9214589741\"")
            buildConfigField("String", "AD_INTERSTITIAL", "\"ca-app-pub-3940256099942544/1033173712\"")
            buildConfigField("String", "AD_REWARDED", "\"ca-app-pub-3940256099942544/5224354917\"")
            buildConfigField("boolean", "ADS_LIVE", "false")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    // Shared game kit (menus, sound, ads, parental gate, share / rate / more games), compiled into every game.
    sourceSets["main"].java.srcDir("../../SHARED/gamekit/src")

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    androidResources { localeFilters += listOf("en") }
    lint {
        abortOnError = true
        checkReleaseBuilds = true
        disable += listOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
    }
    testOptions { unitTests.isReturnDefaultValues = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

// Guard rail: never produce a release bundle without the production upload key.
tasks.matching { it.name in setOf("bundleRelease", "assembleRelease") }.configureEach {
    doFirst {
        check(signingProps.getProperty("storeFile") != null || project.hasProperty("allowUnsignedRelease")) {
            "Release signing is not configured (${signingPropsFile.path}). Run scripts/create-upload-key.sh, see docs/RELEASE.md."
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.material3)
    implementation(libs.play.services.ads)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)
}
