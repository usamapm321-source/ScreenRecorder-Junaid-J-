import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
//    id("com.google.gms.google-services")
//    id("com.google.firebase.crashlytics")
    id("kotlin-parcelize")
}

android {
    namespace = "com.example.screenrecorder"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.screenrecorder"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        setProperty("archivesBaseName", "Screen Recorder-$versionName vc-$versionCode")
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
        buildConfig = true
    }

    bundle {
        language {
            enableSplit = false
        }
    }
    
}

dependencies {
    implementation("com.squareup.okhttp3:logging-interceptor:5.3.2")

    implementation("androidx.camera:camera-core:$1.3.0")
    implementation("androidx.camera:camera-camera2:$1.3.0")
    implementation("androidx.camera:camera-lifecycle:$1.3.0")
    implementation("androidx.camera:camera-view:$1.3.0")
    implementation("androidx.camera:camera-lifecycle:1.5.2")

    implementation("com.hbb20:ccp:2.7.3")

    implementation("androidx.activity:activity:1.12.1")


//    implementation("com.android.billingclient:billing:7.1.1")

    implementation("com.facebook.shimmer:shimmer:0.5.0")

//    implementation("com.google.android.ump:user-messaging-platform:4.0.0")

//    implementation(platform("com.google.firebase:firebase-bom:34.6.0"))

//    implementation("com.google.firebase:firebase-crashlytics")

//    implementation("com.google.firebase:firebase-analytics")

//    implementation("com.google.firebase:firebase-messaging")

//    implementation("com.google.firebase:firebase-config")

    implementation("com.airbnb.android:lottie:6.7.1")

    implementation("com.intuit.sdp:sdp-android:1.1.1")

    implementation("com.intuit.ssp:ssp-android:1.1.1")

    implementation("com.github.bumptech.glide:glide:5.0.5")

//    implementation("com.google.android.gms:play-services-ads:24.8.0")

    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.recyclerview:recyclerview-selection:1.2.0")

    implementation("androidx.activity:activity-ktx:1.12.1")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0")

    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.appcompat:appcompat:1.7.1")

    implementation("com.google.android.material:material:1.13.0")

    implementation("androidx.constraintlayout:constraintlayout:2.2.1")

    implementation("androidx.navigation:navigation-fragment-ktx:2.9.6")
    implementation("androidx.navigation:navigation-ui-ktx:2.9.6")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")

    // Location Services
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("androidx.media:media:1.7.1")
    implementation(kotlin("script-runtime"))
}