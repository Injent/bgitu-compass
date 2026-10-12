package ru.bgitu.app.core.updates.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import ru.bgitu.app.core.data.liveupdate.LiveUpdateAlarmScheduler
import ru.bgitu.app.core.data.liveupdate.ExactLiveUpdateAlarmScheduler
import org.koin.dsl.module
import ru.bgitu.app.core.data.appupdater.AppUpdateManager
import ru.bgitu.app.core.updates.StandaloneUpdateManager

val flavoredDataModule = module {
    single<LiveUpdateAlarmScheduler> { ExactLiveUpdateAlarmScheduler() }
    singleOf(::StandaloneUpdateManager).bind<AppUpdateManager>()
}
