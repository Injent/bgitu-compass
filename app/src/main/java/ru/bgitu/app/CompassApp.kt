package ru.bgitu.app

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module
import ru.bgitu.app.core.updates.di.flavoredDataModule
import ru.bgitu.app.di.appModule
import ru.bgitu.app.platform.AppConfig
import ru.bgitu.app.platform.AppLogger

class CompassApp : Application() {

    val applicationScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@CompassApp)
            modules(
                module {
                    single { applicationScope }
                    single<AppConfig> { AndroidAppConfig() }
                    single<AppLogger> { AndroidAppLogger() }
                },
                appModule,
                flavoredDataModule
            )
        }
    }
}
