import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.devtools.ksp")
    id("kotlin-parcelize")
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin)
}

android {
    namespace = "com.ujanglukmanbdg.tarucingstory"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.ujanglukmanbdg.tarucingstory"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val properties = Properties()
        properties.load(rootProject.file("local.properties").inputStream())
        buildConfigField("String", "BASE_URL", "\"${properties.getProperty("BASE_URL")}\"")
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
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.play.services.maps)
    implementation(libs.play.services.location)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation (libs.androidx.lifecycle.livedata.ktx)
    implementation (libs.androidx.lifecycle.viewmodel.ktx)
    implementation (libs.androidx.navigation.fragment.ktx)
    implementation (libs.androidx.navigation.ui.ktx)

    implementation (libs.androidx.material3)
    implementation (libs.androidx.fragment.ktx)
    implementation (libs.androidx.annotation)
    implementation (libs.androidx.drawerlayout)

    implementation (libs.glide)
    annotationProcessor (libs.compiler)

    implementation (libs.retrofit)
    implementation (libs.converter.gson)
    implementation (libs.logging.interceptor)

    implementation (libs.androidx.datastore.preferences)

    //noinspection KtxExtensionAvailable
    implementation (libs.androidx.lifecycle.livedata)
    implementation (libs.androidx.activity.ktx)
    implementation (libs.androidx.viewpager2)

   // implementation (libs.circleimageview)
    implementation (libs.lottie)
    implementation (libs.androidx.cardview)
    implementation (libs.androidx.recyclerview)
    implementation(libs.androidx.recyclerview.selection)

    // Dependensi untuk CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.video)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.camera.extensions)

    // Room
    implementation (libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    ksp (libs.androidx.room.compiler)
    annotationProcessor(libs.androidx.room.compiler)

    // Parsing UTC Time
    implementation(libs.kotlinx.datetime)
    implementation(libs.androidx.swiperefreshlayout)

    // Paging
    implementation (libs.androidx.paging.runtime.ktx)
    implementation (libs.androidx.room.paging)

    //mockito
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.inline)

    //special testing
    testImplementation(libs.androidx.core.testing)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.core.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)

}