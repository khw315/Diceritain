import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin)
    alias(libs.plugins.ksp)
    id("com.mikepenz.aboutlibraries.plugin") version "12.2.4"
}

tasks.register<Copy>("copyAboutLibrariesJson") {
    // This gets the variant name from the Gradle task names (like assembleDebug, mergeReleaseAssets, etc.)
    val variantName = gradle.startParameter.taskNames
        .firstOrNull { it.contains("Debug", ignoreCase = true) || it.contains("Release", ignoreCase = true) }
        ?.let { task ->
            Regex("(debug|release)", RegexOption.IGNORE_CASE)
                .find(task)?.value?.lowercase()
        } ?: "debug" // fallback if variant can't be detected

    val sourceFile = file("$buildDir/intermediates/libraries.json/$variantName/libraries.json")

    from(sourceFile)
    into("src/main/assets")
    rename("libraries.json", "aboutlibraries.json")

    doFirst {
        if (!sourceFile.exists()) {
            throw GradleException("Missing generated libraries.json for variant '$variantName'. Did you run :app:exportLibraries?")
        }
    }
}

tasks.named("preBuild") {
    dependsOn("copyAboutLibrariesJson")
}

fun getApi(propertyKey: String): String {
    val properties = Properties()
    val localProperties = rootProject.file("local.properties")
    if (localProperties.exists()) {
        properties.load(localProperties.inputStream())
    }
    return properties.getProperty(propertyKey, "")
}

android {
    namespace = "khw315.diceritain"
    compileSdk = 36

    defaultConfig {
        applicationId = "khw315.diceritain"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "BASE_URL", "\"${getApi("API_BASE_URL_DICODING_STORY")}\"")
        manifestPlaceholders["MAPS_API_KEY"] = getApi("MAPS_API_KEY")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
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

    // Ad
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)
    implementation(libs.retrofit)
    implementation(libs.retrofit2.converter.gson)
    implementation(libs.logging.interceptor)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.exifinterface)
    implementation(libs.glide)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.paging.common.android)
    implementation(libs.androidx.paging.runtime.ktx)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)
    ksp(libs.androidx.room.compiler)
    implementation(libs.aboutlibraries)
    implementation(libs.androidx.browser)

    // For testing paging 3
    androidTestImplementation(libs.androidx.core.testing) //InstantTaskExecutorRule
    androidTestImplementation(libs.kotlinx.coroutines.test) //TestDispatcher

    testImplementation(libs.androidx.core.testing) // InstantTaskExecutorRule
    testImplementation(libs.kotlinx.coroutines.test) //TestDispatcher
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.inline)

    androidTestImplementation(libs.espresso.intents) //IntentsTestRule
    androidTestImplementation(libs.espresso.contrib) //RecyclerViewActions

    implementation(libs.androidx.espresso.idling.resource)
}