import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

}

// Release signing: upload key + passwords live OUTSIDE the repository (~/keystores/kidsclassquiz/keystore.properties).
val signingProps = Properties().apply {
    val f = File(System.getProperty("user.home") + "/keystores/kidsclassquiz/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.mayank.kidsclassquiz"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mayank.kidsclassquiz"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        release {
            // R8: removes unused code + resources (much smaller download).
            // Keep rules for the WebView bridge are in proguard-rules.pro.
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Put the native libraries' symbol tables into the .aab so Play
            // can read crash/ANR stack traces in native code (androidx). Needs the NDK installed (SDK Manager -> SDK Tools).
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    implementation("com.google.android.gms:play-services-ads:25.5.0")
    // Hides the other part of the Kids Quiz website before a page draws (addDocumentStartJavaScript)
    implementation("androidx.webkit:webkit:1.12.1")
    // ActivityResult APIs need Fragment 1.3+ (it came with the sign-in libraries in Kids Quiz)
    implementation("androidx.fragment:fragment-ktx:1.8.5")

    // No AdMob mediation adapters (removed in 1.0.22, Dec 2026). Google Play rejected
    // the app under the Families policy for ad content above the app's rating. Our
    // G rating limit and AdMob's category blocks only cover Google's own ads, not
    // the ads of mediated networks (Chartboost, Unity, Liftoff, DT Exchange were here).



    implementation("com.google.android.play:app-update-ktx:2.1.0")
    // Google Play In-App Review: the native star-rating sheet inside the app
    implementation("com.google.android.play:review-ktx:2.0.2")
    // Play Install Referrer: after installing from a friend's challenge link, open that game once
    implementation("com.android.installreferrer:installreferrer:2.2")


    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}