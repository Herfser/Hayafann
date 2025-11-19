import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
}

val localProps = gradleLocalProperties(rootDir)
fun propOrEmpty(key: String) = localProps.getProperty(key, "")

android {
    namespace = "com.example.hayyafann"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.company.hayyafann"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "MPESA_CONSUMER_KEY", "\"${propOrEmpty("MPESA_CONSUMER_KEY")}\"")
        buildConfigField("String", "MPESA_CONSUMER_SECRET", "\"${propOrEmpty("MPESA_CONSUMER_SECRET")}\"")
        buildConfigField("String", "MPESA_PASSKEY", "\"${propOrEmpty("MPESA_PASSKEY")}\"")
        buildConfigField("String", "MPESA_SHORTCODE", "\"${propOrEmpty("MPESA_SHORTCODE")}\"")
        buildConfigField("String", "MPESA_CALLBACK_URL", "\"${propOrEmpty("MPESA_CALLBACK_URL")}\"")
        buildConfigField("String", "MPESA_ENVIRONMENT", "\"${propOrEmpty("MPESA_ENVIRONMENT").ifBlank { "sandbox" }}\"")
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
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation("io.coil-kt:coil:2.6.0")
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    
    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)

    // Networking & async
    implementation(libs.retrofit)
    implementation(libs.retrofit.moshi)
    implementation(libs.okhttp.logging)
    implementation(libs.moshi)
    implementation(libs.coroutines.android)
    
    implementation(project(":unityLibrary"))
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
