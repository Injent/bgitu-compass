package ru.bgitu.app.core.updates.di

import ru.bgitu.app.core.data.liveupdate.LiveUpdateAlarmScheduler
import ru.bgitu.app.core.data.liveupdate.InExactLiveUpdateAlarmScheduler
import org.koin.dsl.module
import ru.bgitu.app.core.data.appupdater.AppUpdateManager
import ru.bgitu.app.core.updates.GooglePlayAppUpdateManager

val flavoredDataModule = module {
    single<LiveUpdateAlarmScheduler> { InExactLiveUpdateAlarmScheduler() }
    // Register activity callbacks before MainActivity is created.
    single<AppUpdateManager>(createdAtStart = true) { GooglePlayAppUpdateManager(get(), get()) }
}
