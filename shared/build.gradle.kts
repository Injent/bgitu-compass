plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "ru.bgitu.app"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        androidResources.enable = true
        withHostTest {}
    }
    /*
    js {
        browser {
            commonWebpackConfig {
                cssSupport {
                    enabled.set(true)
                }
            }
        }
        binaries.executable()
    }
    */
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    compilerOptions {
        optIn.addAll("kotlinx.coroutines.ExperimentalCoroutinesApi", "kotlinx.cinterop.ExperimentalForeignApi")
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    applyDefaultHierarchyTemplate()
    sourceSets {
        commonMain.dependencies {
            api(compose.runtime)
            api(compose.foundation)
            api(compose.ui)
            api(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(compose.preview)
            api("org.jetbrains.compose.material3:material3:1.12.0-alpha03")
            implementation("org.jetbrains.compose.material3.adaptive:adaptive:1.2.0")
            api("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
            api("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
            api("androidx.navigation3:navigation3-runtime:1.1.1")
            api("org.jetbrains.androidx.navigation3:navigation3-ui:1.1.1")
            implementation("androidx.lifecycle:lifecycle-viewmodel-navigation3:2.11.0")
            api(libs.kotlinx.serialization.json)
            api(libs.kotlinx.datetime)
            api(libs.ktor.core)
            implementation(libs.ktor.logging)
            implementation(libs.ktor.contentNegotiation)
            implementation(libs.ktor.kotlinx.json)
            api("io.insert-koin:koin-core:4.2.1")
            api("io.insert-koin:koin-compose:4.2.1")
            api("io.insert-koin:koin-compose-viewmodel:4.2.1")
            implementation(libs.apiresult)
            implementation(libs.reorderable)
            implementation(libs.haze)
            implementation(libs.haze.blur)
            implementation(libs.haze.materials)
        }

        androidMain.dependencies {
            implementation(libs.androidx.compose.ui.text.google.fonts)
            api(libs.androidx.datastore)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.startup)
            implementation(libs.androidx.splashScreen)
            implementation(libs.androidx.browser)
            implementation(libs.androidx.work.runtime.ktx)
            implementation(libs.glance.widget)
            implementation(libs.glance)
            implementation(libs.glance.appwidget.host)
            implementation(libs.glance.preview)
            implementation(libs.glance.appwidget.preview)
            implementation(compose.uiTooling)
            implementation(libs.ktor.okhttp)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.android)
            implementation(libs.koin.android.compose)
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.analytics)
            implementation(libs.firebase.crashlytics)
            implementation(libs.firebase.messaging)
        }
        iosMain.dependencies {
            api(libs.androidx.datastore)
            implementation("androidx.datastore:datastore-core-okio:1.2.1")
            implementation("io.ktor:ktor-client-darwin:3.4.3")
            implementation(libs.connectivity.apple)
        }
        /*
        jsMain.dependencies {
            implementation(libs.store)
            api("org.jetbrains.compose.html:html-core:1.12.0")
            implementation("io.ktor:ktor-client-js:3.4.3")
        }
        */
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
            implementation("io.ktor:ktor-client-mock:${libs.versions.ktor.get()}")
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "ru.bgitu.app.resources"
}
