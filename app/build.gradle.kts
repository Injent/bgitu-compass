import com.android.build.api.dsl.ApplicationExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

configure<ApplicationExtension> {
    namespace = "ru.bgitu.launcher"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ru.bgitu.app"
        minSdk = 26
        targetSdk {
            version = release(36)
        }
        versionCode = 20
        versionName = "21.9.26"

        buildConfigField("String", "BASE_URL", "\"https://compass.bgitu.ru\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions.add("distribution")
    productFlavors {
        create("standalone") {
            dimension = "distribution"
        }
        create("rustore") {
            dimension = "distribution"
        }
        create("googlePlay") {
            dimension = "distribution"
        }
    }

    val keystorePropertiesFile = rootProject.file("cert/release.properties")
    signingConfigs {
        if (keystorePropertiesFile.exists()) create("release") {
            val props = Properties()
            keystorePropertiesFile.inputStream().use(props::load)

            storeFile = rootProject.file(props.getProperty("storeFile"))
            storePassword = props.getProperty("storePassword")
            keyAlias = props.getProperty("keyAlias")
            keyPassword = props.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release") ?: signingConfig
        }
        debug {
            resValue("string", "app_name", "Compass Debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release") ?: signingConfig
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        resValues = true
        compose = true
        buildConfig = true
    }
}

composeCompiler {
    stabilityConfigurationFiles.add {
        rootProject.layout.projectDirectory.file("stability_config.conf").asFile
    }
    reportsDestination = layout.buildDirectory.dir("compose_compiler")
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
        optIn.addAll(
            "kotlinx.coroutines.ExperimentalCoroutinesApi"
        )
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.work.runtime.ktx)
    "rustoreImplementation"(platform(libs.rustore.bom))
    "rustoreImplementation"(libs.rustore.appupdate)
    "googlePlayImplementation"(libs.googlePlay.appUpdate)
    "googlePlayImplementation"(libs.googlePlay.appUpdate.ktx)
}
