package ru.bgitu.app.core.updates

import com.google.android.play.core.install.model.AppUpdateType
import ru.bgitu.app.core.data.appupdater.AppUpdateInfo

@JvmInline
value class GooglePlayAppUpdateInfo(
    val info: com.google.android.play.core.appupdate.AppUpdateInfo,
) : AppUpdateInfo {
    override val isStandalone: Boolean get() = false
}

// Play reports when this device learned of the update, not its publication date.
internal fun googlePlayUpdateType(stalenessDays: Int?): Int =
    if ((stalenessDays ?: 0) <= 7) AppUpdateType.FLEXIBLE else AppUpdateType.IMMEDIATE
