package ru.bgitu.app.di
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import okio.*
import okio.Path.Companion.toPath
import ru.bgitu.app.core.data.profkom.ProfkomRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.*
import platform.Foundation.*
import ru.bgitu.app.core.datastore.*
import ru.bgitu.app.core.datastore.model.*
import ru.bgitu.app.core.network.di.networkModule
import ru.bgitu.app.core.data.*
import ru.bgitu.app.core.data.schedule.*
import ru.bgitu.app.core.data.remoteconfig.*
import ru.bgitu.app.core.data.notifications.*
import ru.bgitu.app.core.data.liveupdate.*
import ru.bgitu.app.core.data.util.*
import ru.bgitu.app.core.data.appupdater.*
import ru.bgitu.app.sync.WorkManagerSyncManager
import kotlinx.coroutines.flow.MutableStateFlow
import ru.bgitu.app.platform.AppConfig
import ru.bgitu.app.platform.IosAppConfig

val appModule = module {
    single { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    includes(networkModule, viewModelsModule)
    single {
        val directory = NSFileManager.defaultManager.URLForDirectory(
            NSApplicationSupportDirectory, NSUserDomainMask, null, true, null
        ) ?: error("Application Support directory is unavailable")
        DataStoreFactory.create(
            storage = OkioStorage(FileSystem.SYSTEM, IosUserPrefsSerializer) {
                "${directory.path}/settings.json".toPath()
            },
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            corruptionHandler = ReplaceFileCorruptionHandler { UserPrefs() }
        )
    }
    singleOf(::SettingsRepository)
    singleOf(::RemoteConfigRepository)
    singleOf(::ProfkomRepository)
    singleOf(::ScheduleRepository)
    singleOf(::GroupsRepository)
    singleOf(::TeachersRepository)
    singleOf(::FirebaseNotificationsRepository)
    singleOf(::LiveUpdateNotificationManager)
    singleOf(::AcademicWeekProvider)
    singleOf(::NetworkMonitor)
    singleOf(::IosTimeMonitor).bind<TimeMonitor>()
    singleOf(::IosAppConfig).bind<AppConfig>()
    singleOf(::WorkManagerSyncManager)
    single<AppUpdateManager> { object : AppUpdateManager {
        override val appUpdateState = MutableStateFlow<AppUpdateState>(AppUpdateState.Unknown)
        override suspend fun fetchAppUpdateInfo(): AppUpdateInfo? = null
        override suspend fun startUpdateFlow(): Result<Unit> = Result.success(Unit)
    } }
}
private object IosUserPrefsSerializer : OkioSerializer<UserPrefs> {
    private val format = Json { ignoreUnknownKeys = true; coerceInputValues = true; encodeDefaults = true }
    override val defaultValue = UserPrefs()
    override suspend fun readFrom(source: BufferedSource): UserPrefs = format.decodeFromString(source.readUtf8())
    override suspend fun writeTo(t: UserPrefs, sink: BufferedSink) { sink.writeUtf8(format.encodeToString(t)) }
}
