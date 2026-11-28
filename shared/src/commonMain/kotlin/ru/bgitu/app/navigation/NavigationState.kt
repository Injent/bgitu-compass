package ru.bgitu.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import ru.bgitu.app.feature.groups.Groups
import ru.bgitu.app.feature.groups.GroupsSearch
import ru.bgitu.app.feature.notifications.NotificationsKey
import ru.bgitu.app.feature.schedule.ScheduleKey
import ru.bgitu.app.feature.settings.AboutAppKey
import ru.bgitu.app.feature.settings.DataSettingsKey
import ru.bgitu.app.feature.settings.DesignSettingsKey
import ru.bgitu.app.feature.settings.NotificationsSettingsKey
import ru.bgitu.app.feature.settings.SettingsKey
import ru.bgitu.app.feature.teachers.TeacherScheduleKey
import ru.bgitu.app.feature.teachers.TeachersKey
import ru.bgitu.app.feature.teachers.TeachersSearchKey
import ru.bgitu.app.feature.update.UpdateNavKey

private val navigationSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(ScheduleKey::class, ScheduleKey.serializer())
            subclass(Groups::class, Groups.serializer())
            subclass(GroupsSearch::class, GroupsSearch.serializer())
            subclass(NotificationsKey::class, NotificationsKey.serializer())
            subclass(SettingsKey::class, SettingsKey.serializer())
            subclass(DesignSettingsKey::class, DesignSettingsKey.serializer())
            subclass(NotificationsSettingsKey::class, NotificationsSettingsKey.serializer())
            subclass(DataSettingsKey::class, DataSettingsKey.serializer())
            subclass(AboutAppKey::class, AboutAppKey.serializer())
            subclass(TeachersKey::class, TeachersKey.serializer())
            subclass(TeachersSearchKey::class, TeachersSearchKey.serializer())
            subclass(TeacherScheduleKey::class, TeacherScheduleKey.serializer())
            subclass(UpdateNavKey::class, UpdateNavKey.serializer())
        }
    }
}

@Composable
fun rememberNavigationState(
    startRoute: NavKey,
    topLevelRoutes: List<NavKey>
): NavigationState {

    val topLevelRoute = rememberSerializable(
        startRoute, topLevelRoutes,
        stateSerializer = PolymorphicSerializer(NavKey::class),
        configuration = navigationSavedStateConfiguration
    ) {
        mutableStateOf(startRoute)
    }

    val backStacks = topLevelRoutes.associateWith { key -> rememberNavBackStack(navigationSavedStateConfiguration, key) }

    return remember(startRoute, topLevelRoutes) {
        NavigationState(
            startRoute = startRoute,
            topLevelRoute = topLevelRoute,
            backStacks = backStacks
        )
    }
}


class NavigationState(
    val startRoute: NavKey,
    topLevelRoute: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>
) {
    var topLevelRoute: NavKey by topLevelRoute

    val showNavigationBar by derivedStateOf {
        if (currentKey == NotificationsKey) return@derivedStateOf false
        if (backStacks[this.topLevelRoute]?.contains(UpdateNavKey) == true) return@derivedStateOf false
        if (backStacks[this.topLevelRoute]?.contains(Groups) == true) {
            return@derivedStateOf false
        }
        true
    }

    val currentSubStack: NavBackStack<NavKey>
        get() = backStacks[topLevelRoute]
            ?: error("Sub stack for $topLevelRoute does not exist")

    val currentKey: NavKey by derivedStateOf { currentSubStack.last() }

    @Composable
    fun toDecoratedEntries(
        entryProvider: (NavKey) -> NavEntry<NavKey>
    ): SnapshotStateList<NavEntry<NavKey>> {
        val decoratedEntries = backStacks.mapValues { (_, stack) ->
            val decorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                rememberSharedViewModelStoreNavEntryDecorator()
            )
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = decorators,
                entryProvider = entryProvider
            )
        }

        return getTopLevelRoutesInUse()
            .flatMap { decoratedEntries[it] ?: emptyList() }
            .toMutableStateList()
    }

    private fun getTopLevelRoutesInUse() : List<NavKey> =
        if (topLevelRoute == startRoute) {
            listOf(startRoute)
        } else {
            listOf(startRoute, topLevelRoute)
        }
}
