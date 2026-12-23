import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // Always applied: it injects the build ID the Crashlytics SDK requires at startup.
    alias(libs.plugins.firebase.crashlytics)
}

// Firebase client config. When app/google-services.json is present (the real
// UdhaarOS Firebase project) the Google Services + Crashlytics plugins are applied.
// Without it, only debug builds against the Firebase Local Emulator Suite work
// (demo-udhaaros project); release builds refuse to build.
val hasGoogleServices = file("google-services.json").exists()
if (hasGoogleServices) {
    apply(plugin = libs.plugins.google.services.get().pluginId)
}

// -PuseFirebaseEmulator=true  -> debug build talks to the local emulators.
// -PfirebaseEmulatorHost=...   -> defaults to 10.0.2.2 (host loopback from the Android emulator).
val useEmulator = (findProperty("useFirebaseEmulator") as String?)?.toBoolean() ?: !hasGoogleServices
val emulatorHost = (findProperty("firebaseEmulatorHost") as String?) ?: "10.0.2.2"

// Google sign-in needs the project's OAuth *web* client ID (client_type 3), which
// google-services.json contains once Google is enabled in Firebase Authentication.
@Suppress("UNCHECKED_CAST")
val googleWebClientId: String = if (!hasGoogleServices) "" else runCatching {
    val json = groovy.json.JsonSlurper().parse(file("google-services.json")) as Map<String, Any?>
    (json["client"] as List<Map<String, Any?>>)
        .flatMap { (it["oauth_client"] as? List<Map<String, Any?>>).orEmpty() }
        .firstOrNull { it["client_type"].toString() == "3" }?.get("client_id")?.toString().orEmpty()
}.getOrDefault("")

// Login method: phone OTP needs the Firebase Blaze plan for real SMS. Until it is
// enabled, the app signs in with Google. Flip with -PphoneLogin=true.
val phoneLoginEnabled = (findProperty("phoneLogin") as String?)?.toBoolean() ?: false

// Release signing: keystore + passwords live OUTSIDE the repository.
// Path: $UDHAAROS_SIGNING_PROPS or ~/keystores/udhaaros/keystore.properties
// Keys: storeFile, storePassword, keyAlias, keyPassword
val signingPropsFile = File(
    System.getenv("UDHAAROS_SIGNING_PROPS")
        ?: "${System.getProperty("user.home")}/keystores/udhaaros/keystore.properties"
)
val signingProps = Properties().apply {
    if (signingPropsFile.exists()) signingPropsFile.inputStream().use { load(it) }
}

// AppKit (ads, our games, Google Drive backup, look) is shared by all utility apps: see ../AppKit.
// This app's ad IDs are in AppKit/ads.json. The AdMob app ID is fixed at build time (AdMob reads it from the
// manifest); the ad unit IDs built in here are only the starting values: the app downloads the same file.
@Suppress("UNCHECKED_CAST")
val appKitAds = ((groovy.json.JsonSlurper().parse(rootDir.resolve("../AppKit/ads.json")) as Map<String, Any>)["apps"]
    as Map<String, Map<String, Any>>).getValue("com.mayank.udhaaros")
// "own" = the app's own AdMob app (app ID + units); the top level stays for builds made before it.
@Suppress("UNCHECKED_CAST")
val appKitBuild = (appKitAds["own"] as Map<String, Any>?) ?: appKitAds
fun kitQuoted(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.mayank.udhaaros"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mayank.udhaaros"
        minSdk = 24
        targetSdk = 36
        versionCode = 4
        versionName = "1.2.0"
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
        buildConfigField("boolean", "PHONE_LOGIN_ENABLED", phoneLoginEnabled.toString())
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["admobAppId"] = appKitBuild.getValue("appId") as String
        buildConfigField("String", "APPKIT_ADS", kitQuoted(groovy.json.JsonOutput.toJson(appKitBuild)))
        vectorDrawables { useSupportLibrary = true }
    }

    androidResources {
        // Only the app's own languages (drops unused library translations).
        localeFilters += listOf("en", "hi")
    }
    bundle {
        // The language is picked inside the app, so every install needs both English and Hindi,
        // not only the phone's system language that Play would otherwise deliver.
        language { enableSplit = false }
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
            // Debug builds always show Google's test ads (every format) and never real ones.
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "APPKIT_ADS", kitQuoted("""{"banner":"ca-app-pub-3940256099942544/9214589741","interstitial":"ca-app-pub-3940256099942544/1033173712","rewarded":"ca-app-pub-3940256099942544/5224354917","rewardedInterstitial":"ca-app-pub-3940256099942544/5354046379","appOpen":"ca-app-pub-3940256099942544/9257395921","native":"ca-app-pub-3940256099942544/2247696110"}"""))
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", useEmulator.toString())
            buildConfigField("String", "FIREBASE_EMULATOR_HOST", "\"$emulatorHost\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
            // Upload R8 mapping to Crashlytics only with the real Firebase project.
            configure<com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension> {
                mappingFileUploadEnabled = hasGoogleServices
            }
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "false")
            buildConfigField("String", "FIREBASE_EMULATOR_HOST", "\"\"")
        }
    }

    // AppKit sources and its one resource (the Drive backup file share).
    sourceSets["main"].java.srcDir("../../AppKit/src")
    sourceSets["main"].res.srcDir("../../AppKit/res")

    compileOptions {
        // java.time (reports) on Android 7.x
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    androidResources {
        generateLocaleConfig = true
    }
    lint {
        abortOnError = true
        checkReleaseBuilds = true
        error += listOf("MissingTranslation", "ExtraTranslation")
        disable += listOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

// Guard rails: never produce a release bundle without the real Firebase project
// configuration or without the production upload key.
tasks.matching { it.name in setOf("bundleRelease", "assembleRelease") }.configureEach {
    doFirst {
        check(hasGoogleServices) { "app/google-services.json is missing: release builds need the UdhaarOS Firebase project (see docs/FIREBASE_SETUP.md)." }
        check(phoneLoginEnabled || googleWebClientId.isNotBlank()) {
            "Google sign-in is not configured: enable Google in Firebase Authentication and download a fresh app/google-services.json."
        }
        check(signingProps.getProperty("storeFile") != null || project.hasProperty("allowUnsignedRelease")) {
            "Release signing is not configured (${signingPropsFile.path}). See docs/RELEASE.md."
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(libs.androidx.core.ktx)
    implementation("com.google.android.gms:play-services-ads:25.5.0")
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.core)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
