package ru.bgitu.app.core.updates

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.bgitu.app.core.data.appupdater.AppUpdateInfo
import ru.bgitu.app.core.data.appupdater.AppUpdateManager
import ru.bgitu.app.core.data.appupdater.AppUpdateState
import ru.rustore.sdk.appupdate.listener.InstallStateUpdateListener
import ru.rustore.sdk.appupdate.manager.factory.RuStoreAppUpdateManagerFactory
import ru.rustore.sdk.appupdate.model.AppUpdateOptions
import ru.rustore.sdk.appupdate.model.AppUpdateType
import ru.rustore.sdk.appupdate.model.InstallStatus
import ru.rustore.sdk.core.exception.RuStoreNotInstalledException
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class RuStoreAppUpdateManager(
    private val context: Context,
) : AppUpdateManager {

    private val ruStoreUpdateManager by lazy { RuStoreAppUpdateManagerFactory.create(context) }
    private var appUpdateInfo: RuStoreAppUpdateInfo? = null

    private val _appUpdateState = MutableStateFlow<AppUpdateState>(AppUpdateState.Unknown)
    override val appUpdateState: StateFlow<AppUpdateState> = _appUpdateState.asStateFlow()

    override suspend fun fetchAppUpdateInfo(): AppUpdateInfo? = suspendCancellableCoroutine { continuation ->
        ruStoreUpdateManager.getAppUpdateInfo()
            .addOnSuccessListener {
                val info = RuStoreAppUpdateInfo(it)
                appUpdateInfo = info
                if (it.updateAvailability == ru.rustore.sdk.appupdate.model.UpdateAvailability.UPDATE_AVAILABLE) {
                    _appUpdateState.value = AppUpdateState.ReadyToInstall
                }
                continuation.resume(info)
            }
            .addOnFailureListener { e ->
                if (e !is RuStoreNotInstalledException) {
                    Log.e("RuStoreAppUpdateManager", "Failed to get app update info", e)
                }
                continuation.resume(null)
            }
    }

    override suspend fun startUpdateFlow(): Result<Unit> = suspendCancellableCoroutine { continuation ->
        val listener = object : InstallStateUpdateListener {
            override fun onStateUpdated(state: ru.rustore.sdk.appupdate.model.InstallState) {
                when (state.installStatus) {
                    InstallStatus.DOWNLOADING -> {
                        val progress = if (state.totalBytesToDownload > 0) {
                            state.bytesDownloaded.toFloat() / state.totalBytesToDownload
                        } else 0f
                        _appUpdateState.value = AppUpdateState.Downloading(progress)
                    }
                    InstallStatus.DOWNLOADED -> {
                        _appUpdateState.value = AppUpdateState.ReadyToInstall
                    }
                    InstallStatus.FAILED -> {
                        _appUpdateState.value = AppUpdateState.Failed
                    }
                    else -> {}
                }
            }
        }
        ruStoreUpdateManager.registerListener(listener)

        ruStoreUpdateManager.startUpdateFlow(
            appUpdateInfo = appUpdateInfo?.info ?: run {
                continuation.resume(Result.failure(IllegalArgumentException("Update info is null")))
                return@suspendCancellableCoroutine
            },
            appUpdateOptions = AppUpdateOptions.Builder()
                .appUpdateType(AppUpdateType.FLEXIBLE)
                .build()
        )
            .addOnSuccessListener {
                _appUpdateState.value = AppUpdateState.ReadyToInstall
                continuation.resume(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                Log.e("RuStoreAppUpdateManager", "Failed to start update flow", e)
                _appUpdateState.value = AppUpdateState.Failed
                continuation.resume(Result.failure(e))
            }
            .addOnCompletionListener { ruStoreUpdateManager.unregisterListener(listener) }
    }
}
