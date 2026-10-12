package ru.bgitu.app.sync

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager

actual class WorkManagerSyncManager(
    context: Context
) {
    private val workManager = WorkManager.getInstance(context)

    actual fun requestSync(groupId: Int?) {
        workManager.enqueueUniqueWork(
            SyncWorker.NAME,
            ExistingWorkPolicy.KEEP,
            SyncWorker.start(groupId = groupId)
        )
    }
}