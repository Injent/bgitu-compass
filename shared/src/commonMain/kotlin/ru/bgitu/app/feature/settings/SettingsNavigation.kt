package ru.bgitu.app.feature.settings

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.metadata
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import ru.bgitu.app.navigation.Navigator
import ru.bgitu.app.navigation.SharedViewModelStoreNavEntryDecorator
import ru.bgitu.app.ui.EntryProvider

@Serializable
data object SettingsKey : NavKey

@Serializable
data object DesignSettingsKey : NavKey

@Serializable
data object NotificationsSettingsKey : NavKey

@Serializable
data object DataSettingsKey : NavKey

@Serializable
data object AboutAppKey : NavKey

fun EntryProvider.settingsGraph(navigator: Navigator) {
    entry<SettingsKey>(
        clazzContentKey = { it.toString() },
    ) {
        SettingsScreen(
            onBack = navigator::goBack,
            onNavigate = navigator::navigate
        )
    }
    entry<DesignSettingsKey>(
        clazzContentKey = { it.toString() },
        metadata = SharedViewModelStoreNavEntryDecorator.parent(SettingsKey) + Transition,
    ) {
        DesignScreen(
            viewModel = koinViewModel(),
            onBack = navigator::goBack
        )
    }
    entry<DataSettingsKey>(
        clazzContentKey = { it.toString() },
        metadata = SharedViewModelStoreNavEntryDecorator.parent(SettingsKey) + Transition
    ) {
        DataSettingsScreen(
            viewModel = koinViewModel(),
            onBack = navigator::goBack
        )
    }
    entry<NotificationsSettingsKey>(
        clazzContentKey = { it.toString() },
        metadata = SharedViewModelStoreNavEntryDecorator.parent(SettingsKey) + Transition
    ) {
        NotificationsScreen(
            viewModel = koinViewModel(),
            onBack = navigator::goBack
        )
    }
    entry<AboutAppKey>(
        clazzContentKey = { it.toString() },
        metadata = SharedViewModelStoreNavEntryDecorator.parent(SettingsKey) + Transition
    ) {
        AboutAppScreen(
            onBack = navigator::goBack
        )
    }
}

private val Transition =
    NavDisplay.transitionSpec {
        if (initialState.key is SettingsKey) {
            slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
        } else {
            EnterTransition.None togetherWith ExitTransition.None
        }
    } +
    NavDisplay.popTransitionSpec {
        if (targetState.key is SettingsKey) {
            slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
        } else {
            EnterTransition.None togetherWith ExitTransition.None
        }
    }