plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

group = "com.getwemap.example"

val appNamespace = "$group.map"

android {
    namespace = appNamespace
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        applicationId = appNamespace

        val commonVersionCode = (rootProject.properties["commonVersionCode"] as? String)?.toInt() ?: 0
        versionCode = commonVersionCode
        versionName = project.version.toString()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        viewBinding = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
    }
}

dependencies {
    implementation(project(":common"))
    implementation(project(":common-map"))

    implementation(libs.wemap.map)
    implementation(libs.wemap.map.compose)
    implementation(libs.wemap.map.widgets)
    implementation(libs.wemap.positioning.fused.gms)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.preference.ktx)

    // it depends on the Vulkan-only `android-sdk`, which duplicates every class of the multiBackend one the Wemap
    // map SDK ships — see "Choosing a renderer" in the Map SDK's getting started guide
    implementation(libs.maplibre.annotation.v9) {
        exclude(group = "org.maplibre.gl", module = "android-sdk")
    }
    // LevelsScreen draws its circle with TurfTransformation; the Wemap SDKs keep Turf to themselves
    implementation(libs.maplibre.turf)

}
