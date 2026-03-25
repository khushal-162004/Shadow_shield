plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.shadow_shield"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.shadow_shield"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {

    // Android core UI
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Fragment support
    implementation("androidx.fragment:fragment:1.6.2")

    // CardView (used in notes UI)
    implementation("androidx.cardview:cardview:1.0.0")

    // Google Location Services (SOS location)
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // Lifecycle (recommended for background components)
    implementation("androidx.lifecycle:lifecycle-runtime:2.7.0")

    // CameraX (for future facial recognition)
    implementation("androidx.camera:camera-core:1.3.3")
    implementation("androidx.camera:camera-camera2:1.3.3")
    implementation("androidx.camera:camera-lifecycle:1.3.3")
    implementation("androidx.camera:camera-view:1.3.3")

    // Unit testing
    testImplementation(libs.junit)

    // Android testing
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}