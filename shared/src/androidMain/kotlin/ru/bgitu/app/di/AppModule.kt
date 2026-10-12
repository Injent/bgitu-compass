package ru.bgitu.app.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ru.bgitu.app.core.data.di.dataModule
import ru.bgitu.app.core.datastore.di.dataStoreModule
import ru.bgitu.app.core.network.di.networkModule
import ru.bgitu.app.feature.widget.di.widgetModule
import ru.bgitu.app.sync.WorkManagerSyncManager

val appModule = module {
    includes(
        dataStoreModule,
        networkModule,
        dataModule,
        widgetModule
    )
    singleOf(::WorkManagerSyncManager)

    includes(viewModelsModule)
}