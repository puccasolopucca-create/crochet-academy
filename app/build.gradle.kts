import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

val keystorePropertiesFile = rootProject.file("key.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

val admobPropertiesFile = rootProject.file("admob.properties")
val admobProperties = Properties()
if (admobPropertiesFile.exists()) {
    admobProperties.load(FileInputStream(admobPropertiesFile))
}

fun admobFlag(name: String): Boolean = admobProperties.getProperty(name)?.trim().equals("true", ignoreCase = true)

fun admobValue(name: String): String =
    admobProperties.getProperty(name).orEmpty().trim().replace("\\", "\\\\").replace("\"", "\\\"")

val releaseRequested = gradle.startParameter.taskNames.any { taskName ->
    taskName.contains("Release", ignoreCase = true)
}
if (releaseRequested && !keystorePropertiesFile.exists() && System.getenv("CI") == null) {
    throw GradleException(
        "Release builds require android/key.properties and the existing upload keystore.",
    )
}

android {
    namespace = "com.crochetacademy.crochet_academy"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.crochetacademy.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 4
        versionName = "1.0.3"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("boolean", "ADS_ENABLED", admobFlag("enabled").toString())
        buildConfigField("String", "ADMOB_APP_ID", "\"${admobValue("appId")}\"")
        buildConfigField("String", "ADMOB_BANNER_HOME", "\"${admobValue("bannerHome")}\"")
        buildConfigField("String", "ADMOB_BANNER_LEARN", "\"${admobValue("bannerLearn")}\"")
        buildConfigField("String", "ADMOB_BANNER_PATTERNS", "\"${admobValue("bannerPatterns")}\"")
        manifestPlaceholders["admobAppId"] = admobProperties.getProperty("appId").orEmpty().trim()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("release") {
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "ADS_ENABLED", "true")
            buildConfigField("boolean", "USE_OFFICIAL_TEST_ADS", "true")
            buildConfigField("String", "ADMOB_DEBUG_GEOGRAPHY", "\"EEA\"")
            buildConfigField("String", "ADMOB_DEBUG_TEST_DEVICES", "\"${admobValue("debugTestDevices")}\"")
            // Debug builds always use Google's sample ids, never the production ones.
            buildConfigField("String", "ADMOB_APP_ID", "\"\"")
            buildConfigField("String", "ADMOB_BANNER_HOME", "\"\"")
            buildConfigField("String", "ADMOB_BANNER_LEARN", "\"\"")
            buildConfigField("String", "ADMOB_BANNER_PATTERNS", "\"\"")
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            buildConfigField("boolean", "ADS_ENABLED", admobFlag("enabled").toString())
            buildConfigField("boolean", "USE_OFFICIAL_TEST_ADS", "false")
            buildConfigField("String", "ADMOB_DEBUG_GEOGRAPHY", "\"\"")
            buildConfigField("String", "ADMOB_DEBUG_TEST_DEVICES", "\"\"")
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.02.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.12.2")
    implementation("androidx.navigation:navigation-compose:2.9.8")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    implementation("com.google.android.gms:play-services-ads:25.5.0")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")

    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
