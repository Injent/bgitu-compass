package ru.bgitu.app.core.updates

import android.app.Activity
import android.app.AlertDialog
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions

import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.requestAppUpdateInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.bgitu.app.MainActivity
import ru.bgitu.app.core.data.appupdater.AppUpdateInfo
import ru.bgitu.app.core.data.appupdater.AppUpdateManager
import ru.bgitu.app.core.data.appupdater.AppUpdateState
import ru.bgitu.launcher.R

class GooglePlayAppUpdateManager(
    context: Context,
    private val applicationScope: CoroutineScope,
) : AppUpdateManager, Application.ActivityLifecycleCallbacks {
    private val playManager = AppUpdateManagerFactory.create(context)
    private val activity = MutableStateFlow<Activity?>(null)
    private val state = MutableStateFlow<AppUpdateState>(AppUpdateState.Unknown)
    override val appUpdateState = state.asStateFlow()
    private var flowRunning = false
    // Version the user declined in a FLEXIBLE prompt during this process; prevents re-prompting
    // on every MainActivity recreation (rotation, theme/locale change).
    private var declinedFlexibleVersionCode: Int? = null
    private var installDialog: AlertDialog? = null

    private val installListener = InstallStateUpdatedListener { install ->
        when (install.installStatus()) {
            InstallStatus.DOWNLOADING -> state.value = AppUpdateState.Downloading(
                if (install.totalBytesToDownload() > 0) {
                    install.bytesDownloaded().toFloat() / install.totalBytesToDownload()
                } else 0f
            )
            InstallStatus.DOWNLOADED -> {
                state.value = AppUpdateState.ReadyToInstall
                activity.value?.let(::offerInstallation)
            }
            InstallStatus.FAILED -> state.value = AppUpdateState.Failed
            InstallStatus.CANCELED, InstallStatus.INSTALLED -> state.value = AppUpdateState.Unknown
            else -> {}
        }
    }

    init {
        (context.applicationContext as Application).registerActivityLifecycleCallbacks(this)
    }

    override suspend fun fetchAppUpdateInfo(): AppUpdateInfo? = try {
        val info = playManager.requestAppUpdateInfo()
        if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE ||
            info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS ||
            info.installStatus() == InstallStatus.DOWNLOADED
        ) GooglePlayAppUpdateInfo(info) else null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Failed to get app update info", e)
        null
    }

    override suspend fun startUpdateFlow(): Result<Unit> = withContext(Dispatchers.Main.immediate) {
        if (flowRunning) return@withContext Result.success(Unit)
        flowRunning = true
        var flowStarted = false
        try {
            val host = activity.filterNotNull().first()
            // A Play AppUpdateInfo can only be used once, so always request a fresh one.
            val info = playManager.requestAppUpdateInfo()
            // The activity may have been paused while the info was being requested.
            if (activity.value !== host || host.isFinishing || host.isDestroyed) {
                return@withContext Result.success(Unit)
            }
            when {
                info.installStatus() == InstallStatus.DOWNLOADED -> offerInstallation(host)
                info.installStatus() == InstallStatus.DOWNLOADING ||
                    info.installStatus() == InstallStatus.PENDING -> Unit
                else -> {
                    val resuming = info.updateAvailability() ==
                        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                    if (!resuming && info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE) {
                        return@withContext Result.success(Unit)
                    }
                    val type = if (resuming) AppUpdateType.IMMEDIATE
                        else googlePlayUpdateType(info.clientVersionStalenessDays())
                    if (!info.isUpdateTypeAllowed(type)) return@withContext Result.success(Unit)
                    val versionCode = info.availableVersionCode()
                    if (type == AppUpdateType.FLEXIBLE && declinedFlexibleVersionCode == versionCode) {
                        return@withContext Result.success(Unit)
                    }
                    playManager.startUpdateFlow(
                        info, host, AppUpdateOptions.newBuilder(type).build()
                    ).addOnCompleteListener { task ->
                        flowRunning = false
                        when {
                            task.isCanceled -> state.value = AppUpdateState.Unknown
                            !task.isSuccessful -> {
                                state.value = AppUpdateState.Failed
                                Log.e(TAG, "Failed to start update flow", task.exception)
                            }
                            task.result == Activity.RESULT_OK -> Unit
                            task.result == Activity.RESULT_CANCELED -> {
                                if (type == AppUpdateType.FLEXIBLE) {
                                    declinedFlexibleVersionCode = versionCode
                                }
                                state.value = AppUpdateState.Unknown
                            }
                            else -> {
                                state.value = AppUpdateState.Failed
                                Log.e(TAG, "Google Play update flow failed: ${task.result}")
                            }
                        }
                    }
                    flowStarted = true
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            state.value = AppUpdateState.Failed
            Log.e(TAG, "Failed to start update flow", e)
            Result.failure(e)
        } finally {
            if (!flowStarted) flowRunning = false
        }
    }

    private fun offerInstallation(host: Activity) {
        state.value = AppUpdateState.ReadyToInstall
        if (installDialog != null || host.isFinishing || host.isDestroyed) return
        installDialog = AlertDialog.Builder(host)
            .setTitle(R.string.feature_update_updateAvailable)
            .setPositiveButton(R.string.feature_update_install) { _, _ ->
                playManager.completeUpdate().addOnFailureListener { e ->
                    state.value = AppUpdateState.Failed
                    Log.e(TAG, "Failed to complete update", e)
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .setOnDismissListener { installDialog = null }
            .show()
    }

    override fun onActivityResumed(host: Activity) {
        if (host !is MainActivity) return
        activity.value = host
        playManager.registerListener(installListener)
        applicationScope.launch(Dispatchers.Main.immediate) {
            val info = (fetchAppUpdateInfo() as? GooglePlayAppUpdateInfo)?.info ?: return@launch
            if (activity.value !== host) return@launch
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                offerInstallation(host)
            } else if (info.updateAvailability() ==
                UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            ) {
                startUpdateFlow()
            }
        }
    }

    override fun onActivityPaused(host: Activity) {
        if (activity.value !== host) return
        activity.value = null
        playManager.unregisterListener(installListener)
        installDialog?.dismiss()
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    private companion object {
        const val TAG = "GooglePlayAppUpdate"
    }
}
