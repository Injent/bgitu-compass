package ru.bgitu.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.jetbrains.compose.web.renderComposable
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ru.bgitu.app.core.datastore.AppDataStore as DataStore
import ru.bgitu.app.core.datastore.BrowserDataStore
import ru.bgitu.app.core.datastore.SettingsRepository
import ru.bgitu.app.core.datastore.model.UserPrefs
import ru.bgitu.app.core.data.remoteconfig.RemoteConfigRepository
import ru.bgitu.app.core.data.schedule.ScheduleRepository
import ru.bgitu.app.core.data.util.AcademicWeekProvider
import ru.bgitu.app.core.data.util.NetworkMonitor
import ru.bgitu.app.core.network.di.networkModule
import ru.bgitu.app.feature.schedule.ScheduleScreenWeb

fun main() {
    val koin = startKoin {
        modules(networkModule, module {
            single<DataStore<UserPrefs>> { BrowserDataStore() }
            singleOf(::SettingsRepository)
            singleOf(::RemoteConfigRepository)
            singleOf(::ScheduleRepository)
            singleOf(::AcademicWeekProvider)
            singleOf(::NetworkMonitor)
            single<ru.bgitu.app.platform.AppConfig> {
                object : ru.bgitu.app.platform.AppConfig {
                    override val baseUrl = "https://compass.bgitu.ru"
                    override val versionName = "1.0.0"
                    override val versionCode = 1
                    override val isDebug = true
                }
            }
        })
    }.koin
    renderComposable(rootElementId = "root") {
        CompositionLocalProvider(
            LocalDensity provides Density(1f),
            LocalLayoutDirection provides LayoutDirection.Ltr
        ) {
            ScheduleScreenWeb(koin.get(), koin.get(), koin.get(), koin.get())
        }
    }
}
