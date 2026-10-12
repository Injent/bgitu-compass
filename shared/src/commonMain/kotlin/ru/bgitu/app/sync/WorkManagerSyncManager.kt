@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package ru.bgitu.app.sync

expect class WorkManagerSyncManager {
    fun requestSync(groupId: Int? = null)
}
