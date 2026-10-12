package ru.bgitu.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.core.context.startKoin
import org.koin.compose.viewmodel.koinViewModel
import org.koin.compose.koinInject
import ru.bgitu.app.core.data.appupdater.AppUpdateManager
import ru.bgitu.app.core.datastore.SettingsRepository
import ru.bgitu.app.core.designsystem.theme.CompassTheme
import ru.bgitu.app.core.utilui.ClearFocusOnImeCloseEffect
import ru.bgitu.app.di.appModule
import ru.bgitu.app.ui.*

fun MainViewController() = run {
    startKoin { modules(appModule) }
    ComposeUIViewController {
        val viewModel = koinViewModel<MainActivityViewModel>()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        if (!uiState.loading) {
            val appState = rememberAppState(uiState.startRoute, koinInject<SettingsRepository>(), koinInject<AppUpdateManager>())
            val features by appState.features.collectAsStateWithLifecycle()
            CompassTheme(uiState.shouldUseDarkTheme(isSystemInDarkTheme()), features) {
                ClearFocusOnImeCloseEffect()
                App(appState, LaunchParams())
            }
        }
    }
}
