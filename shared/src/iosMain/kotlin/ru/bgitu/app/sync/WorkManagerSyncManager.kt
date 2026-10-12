package ru.bgitu.app.sync
import kotlinx.coroutines.*
import ru.bgitu.app.core.data.remoteconfig.RemoteConfigRepository
import ru.bgitu.app.core.data.schedule.ScheduleRepository
actual class WorkManagerSyncManager(
    private val scope: CoroutineScope,
    private val config: RemoteConfigRepository,
    private val schedules: ScheduleRepository
) {
    private var job: Job? = null
    actual fun requestSync(groupId: Int?) {
        if (job?.isActive == true) return
        job = scope.launch {
            config.fetch()
            schedules.sync(groupId)
        }
    }
}
