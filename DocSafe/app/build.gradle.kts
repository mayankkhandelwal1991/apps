import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Release signing: keystore + passwords live OUTSIDE the repository.
// Path: $DOCSAFE_SIGNING_PROPS or ~/keystores/docsafe/keystore.properties
// Keys: storeFile, storePassword, keyAlias, keyPassword
val signingPropsFile = File(
    System.getenv("DOCSAFE_SIGNING_PROPS")
        ?: "${System.getProperty("user.home")}/keystores/docsafe/keystore.properties"
)
val signingProps = Properties().apply {
    if (signingPropsFile.exists()) signingPropsFile.inputStream().use { load(it) }
}

// AppKit (ads, our games, Google Drive backup, look) is shared by all utility apps: see ../AppKit.
// This app's ad IDs are in AppKit/ads.json. The AdMob app ID is fixed at build time (AdMob reads it from the
// manifest); the ad unit IDs built in here are only the starting values: the app downloads the same file.
@Suppress("UNCHECKED_CAST")
val appKitAds = ((groovy.json.JsonSlurper().parse(rootDir.resolve("../AppKit/ads.json")) as Map<String, Any>)["apps"]
    as Map<String, Map<String, Any>>).getValue("com.mayank.docsafe")
// "own" = the app's own AdMob app (app ID + units); the top level stays for builds made before it.
@Suppress("UNCHECKED_CAST")
val appKitBuild = (appKitAds["own"] as Map<String, Any>?) ?: appKitAds
fun kitQuoted(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.mayank.docsafe"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mayank.docsafe"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["admobAppId"] = appKitBuild.getValue("appId") as String
        buildConfigField("String", "APPKIT_ADS", kitQuoted(groovy.json.JsonOutput.toJson(appKitBuild)))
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
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    // AppKit sources and its one resource (the Drive backup file share).
    sourceSets["main"].java.srcDir("../../AppKit/src")
    sourceSets["main"].res.srcDir("../../AppKit/res")

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    androidResources {
        generateLocaleConfig = true
        // Only the app's own languages (drops unused library translations).
        localeFilters += listOf("en", "hi")
    }
    bundle {
        // The language is picked inside the app, so every install needs both English and Hindi,
        // not only the phone's system language that Play would otherwise deliver.
        language { enableSplit = false }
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

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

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
    implementation("com.google.android.gms:play-services-ads:25.5.0")
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.work.testing)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
