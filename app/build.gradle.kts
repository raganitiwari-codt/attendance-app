plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.gms.google-services") version "4.4.2" apply false
}

android {
    namespace = "com.codt.codtattendanceapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.codt.codtattendanceapp"
        minSdk = 27
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }


//    buildTypes {
//        release {
//            isMinifyEnabled = false
//            proguardFiles(
//                getDefaultProguardFile("proguard-android-optimize.txt"),
//                "proguard-rules.pro"
//            )
//        }
//    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    aaptOptions  {
        noCompress += "tflite"
    }
}

//dependencies {
//
//    implementation(libs.androidx.core.ktx)
//    implementation(libs.androidx.appcompat)
//    implementation(libs.material)
//    implementation(libs.androidx.activity)
//    implementation(libs.androidx.constraintlayout)
//    implementation(libs.androidx.room.external.antlr)
//    implementation(libs.firebase.inappmessaging.ktx)
//    implementation(libs.places)
//    implementation(libs.androidx.lifecycle.viewmodel.ktx)
//
//    //implementation(libs.litert)
//    testImplementation(libs.junit)
//    androidTestImplementation(libs.androidx.junit)
//    androidTestImplementation(libs.androidx.espresso.core)
//    // Supabase
//    implementation("io.github.jan-tennert.supabase:supabase-kt:3.1.0")
//    implementation("io.github.jan-tennert.supabase:postgrest-kt:3.1.0")
//    implementation("io.github.jan-tennert.supabase:storage-kt:3.1.0")
//
//    implementation("io.ktor:ktor-client-android:2.4.2")
//    implementation("io.ktor:ktor-client-content-negotiation:2.4.2")
//    implementation("io.ktor:ktor-serialization-kotlinx-json:2.4.2")
//    // Camera
//    implementation("androidx.activity:activity-ktx:1.8.2")
//    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
//    // Image loading
//    implementation("com.github.bumptech.glide:glide:4.16.0")
////    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
////    implementation("io.ktor:ktor-client-android:2.3.7")
//    implementation("com.google.android.material:material:1.12.0")
//
//    implementation("androidx.camera:camera-camera2:1.3.4")
//    implementation("androidx.camera:camera-lifecycle:1.3.4")
//    implementation("androidx.camera:camera-view:1.3.4")
//    implementation("com.google.mlkit:barcode-scanning:17.3.0")
//    implementation("org.tensorflow:tensorflow-lite:2.14.0")
//    implementation("androidx.concurrent:concurrent-futures-ktx:1.2.0")
//
//    implementation("com.google.mlkit:face-detection:16.1.6")
//
//    //implementation("org.tensorflow:tensorflow-lite-support:0.4.3")
//// For using Tasks.await or tasks extensions
//    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
//    implementation("com.github.bumptech.glide:glide:4.16.0")
//    implementation("com.google.guava:guava:33.0.0-android")
//
//
//
//
//}
dependencies {

    // AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.camera.camera2.pipe)
    implementation(libs.play.services.location)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Supabase 3.x
//    implementation("io.github.jan-tennert.supabase:supabase-kt:3.1.0")
//    implementation("io.github.jan-tennert.supabase:postgrest-kt:3.1.0")
//    implementation("io.github.jan-tennert.supabase:storage-kt:3.1.0")
    implementation("io.github.jan-tennert.supabase:supabase-kt:2.4.0")
    implementation("io.github.jan-tennert.supabase:postgrest-kt:2.4.0")
    implementation("io.github.jan-tennert.supabase:storage-kt:2.4.0")

    implementation("io.ktor:ktor-client-core:2.3.7")
    implementation("io.ktor:ktor-client-cio:2.3.7") // or android engine
    implementation("io.ktor:ktor-client-android:2.3.7")
    implementation("io.ktor:ktor-client-content-negotiation:2.3.7")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.7")
    implementation("io.ktor:ktor-client-logging:2.3.7")
    implementation("io.ktor:ktor-client-resources:2.3.7")
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")

    // Camera
    implementation("androidx.camera:camera-camera2:1.3.4")
    implementation("androidx.camera:camera-lifecycle:1.3.4")
    implementation("androidx.camera:camera-view:1.3.4")

    // ML Kit & TensorFlow
    implementation("com.google.android.gms:play-services-mlkit-face-detection:17.1.0")
    implementation("com.google.mlkit:face-detection:16.1.6")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    implementation("org.tensorflow:tensorflow-lite:2.14.0")

    // Other utilities
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.google.guava:guava:33.0.0-android")
    implementation("androidx.concurrent:concurrent-futures-ktx:1.2.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.facebook.shimmer:shimmer:0.5.0")

    //Location Services
    implementation("com.google.android.gms:play-services-location:21.0.1")
}
