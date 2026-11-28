package ru.bgitu.app.feature.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation3.runtime.NavKey
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import ru.bgitu.app.core.data.notifications.FirebaseNotificationsRepository
import ru.bgitu.app.core.designsystem.component.BackButton
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.core.designsystem.theme.CompassTheme
import ru.bgitu.app.core.model.News
import ru.bgitu.app.core.util.formatSmartDateTime
import ru.bgitu.app.core.utilui.component.BlurredTopAppBar
import ru.bgitu.app.core.utilui.formatTextWithLinks
import ru.bgitu.app.navigation.Navigator
import ru.bgitu.app.platform.rememberOpenBrowser
import ru.bgitu.app.resources.Res
import ru.bgitu.app.resources.feature_notifications_empty
import ru.bgitu.app.resources.feature_settings_notifications
import ru.bgitu.app.ui.EntryProvider
import kotlin.time.Instant

@Serializable
data object NotificationsKey : NavKey

internal fun Navigator.openNotifications() {
    if (state.currentKey != NotificationsKey) navigate(NotificationsKey)
}

fun EntryProvider.notificationsScreen(navigator: Navigator) {
    entry<NotificationsKey>(clazzContentKey = { it.toString() }) {
        NotificationsScreen(onBack = navigator::goBack)
    }
}

@Composable
private fun NotificationsScreen(onBack: () -> Unit) {
    val repository = koinInject<FirebaseNotificationsRepository>()
    val cachedNews by repository.cachedNews.collectAsStateWithLifecycle(initialValue = emptyList())
    val notifications = remember(cachedNews) { cachedNews.sortedByDescending { it.postedAt } }

    NotificationsScreenContent(
        notifications = notifications,
        onBack = onBack,
        onMarkAsRead = repository::markAsRead
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NotificationsScreenContent(
    notifications: List<News>,
    onBack: () -> Unit,
    onMarkAsRead: suspend (Int) -> Unit
) {
    val hazeState = rememberHazeState()
    val listState = rememberLazyListState()
    val currentNotifications by rememberUpdatedState(notifications)
    val markAsRead by rememberUpdatedState(onMarkAsRead)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(listState, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            snapshotFlow {
                val layout = listState.layoutInfo
                val visibleIds = layout.visibleItemsInfo
                    .filter {
                        it.offset + it.size > layout.viewportStartOffset &&
                            it.offset < layout.viewportEndOffset
                    }
                    .map { it.key }
                    .toSet()
                currentNotifications.filter { !it.read && it.id in visibleIds }.map { it.id }
            }.collect { ids ->
                ids.forEach { markAsRead(it) }
            }
        }
    }

    Scaffold(
        containerColor = AppTheme.colorScheme.background2,
        topBar = {
            BlurredTopAppBar(
                title = { Text(stringResource(Res.string.feature_settings_notifications)) },
                navigationIcon = {
                    BackButton(
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                },
                hazeState = hazeState,
            )
        }
    ) { innerPadding ->
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(Res.string.feature_notifications_empty),
                    color = AppTheme.colorScheme.foreground2
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(innerPadding).hazeSource(hazeState),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(notifications, key = { _, notification -> notification.id }) { index, notification ->
                    NotificationCard(
                        notification = notification,
                        shape = if (notifications.size == 1) {
                            MaterialTheme.shapes.large
                        } else {
                            ListItemDefaults.segmentedShapes(index, notifications.size).shape
                        }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun NotificationsScreenPreview() {
    var notifications by remember {
        mutableStateOf(
            listOf(
                News(
                    id = 1,
                    title = "Изменения в расписании",
                    body = "Завтра первая пара начнётся в 10:00.\n" +
                        "Проверьте аудиторию перед занятием.\n" +
                        "Подробности на https://compass.bgitu.ru",
                    read = false,
                    postedAt = Instant.parse("2026-11-28T12:00:00Z")
                ),
                News(
                    id = 2,
                    title = "Студенческие мероприятия",
                    body = "В пятницу состоится встреча студенческого совета. " +
                        "Приглашаем обсудить предстоящие мероприятия и предложить свои идеи.\n\n" +
                        "Новости и регистрация — https://bgitu.ru",
                    read = false,
                    postedAt = Instant.parse("2026-11-27T12:00:00Z")
                ),
                News(
                    id = 3,
                    title = "Расписание обновлено",
                    body = "Актуальное расписание доступно в приложении.",
                    read = true,
                    postedAt = Instant.parse("2026-11-26T12:00:00Z")
                )
            )
        )
    }

    CompassTheme {
        NotificationsScreenContent(
            notifications = notifications,
            onBack = {},
            onMarkAsRead = { id ->
                notifications = notifications.map {
                    if (it.id == id) it.copy(read = true) else it
                }
            }
        )
    }
}

@Composable
private fun NotificationCard(notification: News, shape: Shape) {
    val primaryColor = AppTheme.colorScheme.brand
    val openBrowser = rememberOpenBrowser()
    val title = remember(notification.title, primaryColor, openBrowser) {
        formatTextWithLinks(notification.title, primaryColor, openBrowser)
    }
    val content = remember(notification.body, primaryColor, openBrowser) {
        formatTextWithLinks(notification.body, primaryColor, openBrowser)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = AppTheme.colorScheme.background1,
        contentColor = AppTheme.colorScheme.foreground1
    ) {
        Column(
            modifier = Modifier
                .padding(start = 16.dp, top = 12.dp, bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = notification.postedAt.formatSmartDateTime(Locale.current),
                    style = MaterialTheme.typography.labelSmall,
                    color = AppTheme.colorScheme.foreground2,
                    softWrap = false,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
            if (content.isNotEmpty()) {
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 16.dp)
                )
            }
        }
    }
}
