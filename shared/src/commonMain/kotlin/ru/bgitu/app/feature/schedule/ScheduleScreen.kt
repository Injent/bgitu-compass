package ru.bgitu.app.feature.schedule

import androidx.compose.ui.text.intl.Locale
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.bgitu.app.resources.*
import ru.bgitu.app.core.data.profkom.receptionOn
import ru.bgitu.app.core.designsystem.component.AppAlertDialog
import ru.bgitu.app.core.designsystem.component.AppCardDefaults
import ru.bgitu.app.core.designsystem.component.AppContentButton
import ru.bgitu.app.core.designsystem.component.DateSelectorPager
import ru.bgitu.app.core.designsystem.component.DateSelectorPagerState
import ru.bgitu.app.core.designsystem.component.calculateScheduleDate
import ru.bgitu.app.core.designsystem.component.rememberDateSelectorState
import ru.bgitu.app.core.designsystem.icon.CatInBox
import ru.bgitu.app.core.designsystem.icon.Icons
import ru.bgitu.app.core.designsystem.icon.WonderingCat
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.core.model.Group
import ru.bgitu.app.core.model.Lesson
import ru.bgitu.app.core.model.LessonItem
import ru.bgitu.app.core.model.Teacher
import ru.bgitu.app.core.network.model.ScheduleConfigDto
import ru.bgitu.app.core.util.CollectEvent
import ru.bgitu.app.core.util.now
import ru.bgitu.app.core.utilui.LocalFeatures
import ru.bgitu.app.core.utilui.LocalExternalPadding
import ru.bgitu.app.core.utilui.MeasureComposable
import ru.bgitu.app.core.utilui.component.LargeStatusCard
import ru.bgitu.app.core.utilui.component.LoadingIndicatorBox
import ru.bgitu.app.core.utilui.observeTime
import ru.bgitu.app.core.utilui.plus
import ru.bgitu.app.core.utilui.verticalGradientBackground
import ru.bgitu.app.feature.groups.Groups
import ru.bgitu.app.feature.groups.GroupsSearch
import ru.bgitu.app.feature.schedule.component.BellSchedule
import ru.bgitu.app.feature.schedule.component.GroupTabs
import ru.bgitu.app.feature.schedule.component.LessonItem
import ru.bgitu.app.feature.schedule.component.LessonVisualData
import ru.bgitu.app.feature.schedule.component.MaterialAidNotice
import ru.bgitu.app.feature.notifications.openNotifications
import ru.bgitu.app.feature.schedule.component.ScheduleTopAppBar
import ru.bgitu.app.feature.schedule.component.SleepyCatAnimation
import ru.bgitu.app.feature.schedule.component.StatusBar
import ru.bgitu.app.feature.schedule.component.formatStatusDuration
import ru.bgitu.app.feature.schedule.component.getScheduleStatus
import ru.bgitu.app.feature.teachers.TeacherScheduleKey
import ru.bgitu.app.navigation.Navigator
import ru.bgitu.app.platform.rememberNavigationHaptic
import ru.bgitu.app.ui.EntryProvider
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Serializable
data object ScheduleKey : NavKey

fun EntryProvider.scheduleScreen(
    navigator: Navigator,
    hazeState: HazeState,
    groupId: Int? = null,
    date: LocalDate? = null
) {
    entry<ScheduleKey>(
        clazzContentKey = { it.toString() }
    ) {
        val viewModel = koinViewModel<ScheduleViewModel> {
            parametersOf(ScheduleViewModel.Params(date = date, groupId = groupId))
        }
        ScheduleScreen(
            viewModel = viewModel,
            hazeState = hazeState,
            onNavigateToNotifications = navigator::openNotifications,
            onNavigateToGroups = { navigator.navigate(Groups) },
            onNavigateToGroupsSearch = {
                navigator.replaceAll(Groups, GroupsSearch)
            },
            onNavigateToTeacher = {
                navigator.navigate(TeacherScheduleKey(teacherName = it.fullName))
            }
        )
    }
}

@Composable
private fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    hazeState: HazeState,
    onNavigateToNotifications: () -> Unit,
    onNavigateToGroups: () -> Unit,
    onNavigateToGroupsSearch: () -> Unit,
    onNavigateToTeacher: (Teacher) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val startDate by viewModel.startDate.collectAsStateWithLifecycle()
    var deletedGroupDialog by remember { mutableStateOf<DeletedScheduleGroup?>(null) }

    CollectEvent(viewModel.navigateToGroupSearchEvent) {
        onNavigateToGroupsSearch()
    }
    CollectEvent(viewModel.showDeletedGroupDialogEvent) { deletedGroup ->
        deletedGroupDialog = deletedGroup
    }

    val dateSelectorState = rememberDateSelectorState(
        initialDate = { startDate },
        onDateSelected = viewModel::onDateSelected
    )
    CollectEvent(viewModel.setSelectedDateEvent) { date ->
        dateSelectorState.setDate(date = date)
    }

    ScheduleScreenContent(
        uiState = uiState,
        hazeState = hazeState,
        dateSelectorState = dateSelectorState,
        onSelectGroup = viewModel::onSelectGroup,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToGroups = onNavigateToGroups,
        onNavigateToGroupsSearch = onNavigateToGroupsSearch,
        onScheduleDropped = viewModel::onScheduleDropped,
        onNavigateToTeacher = onNavigateToTeacher,
        onHideNotificationsDialog = viewModel::dismissNotificationsDialog
    )

    deletedGroupDialog?.let { deletedGroup ->
        DeletedGroupDialog(
            deletedGroup = deletedGroup,
            onDismissRequest = { deletedGroupDialog = null }
        )
    }
}

@Composable
fun ScheduleScreenContent(
    uiState: ScheduleUiState,
    dateSelectorState: DateSelectorPagerState,
    onSelectGroup: (Group) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToGroups: () -> Unit,
    onNavigateToGroupsSearch: () -> Unit,
    onScheduleDropped: () -> Unit,
    onNavigateToTeacher: (Teacher) -> Unit,
    onHideNotificationsDialog: () -> Unit,
    hazeState: HazeState = rememberHazeState()
) {
    val now by observeTime { 1.minutes }
    var blurTopAppBar by rememberSaveable { mutableStateOf(false) }
    var bellScheduleExpanded by rememberSaveable { mutableStateOf(false) }
    val blurAlpha by animateFloatAsState(
        if (blurTopAppBar) 1f else 0f,
    )
    val features = LocalFeatures.current
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val showGroups = uiState.groups.isNotEmpty() && uiState.scheduleState !is ScheduleState.Dropped
    val navigationHaptic = rememberNavigationHaptic()
    val schedulePager = dateSelectorState.schedulePager
    val isPagerDragged by schedulePager.interactionSource.collectIsDraggedAsState()

    LaunchedEffect(schedulePager, navigationHaptic) {
        var previousPage = schedulePager.currentPage
        var userSwipe = false
        snapshotFlow {
            Triple(schedulePager.currentPage, isPagerDragged, schedulePager.isScrollInProgress)
        }.collect { (page, dragged, scrolling) ->
            if (dragged) userSwipe = true
            if (page != previousPage && userSwipe) navigationHaptic()
            previousPage = page
            if (!scrolling) userSwipe = false
        }
    }

    ru.bgitu.app.platform.NotificationPermissionPrompt(uiState.showNotificationsDialog, onHideNotificationsDialog)

    Scaffold(
        containerColor = AppTheme.colorScheme.background2,
        topBar = {
            Column(
                modifier = Modifier
                    .then(
                        if (features.blurEnabled) {
                            Modifier.hazeBlur(
                                input = HazeInput.Sources(hazeState),
                                style = HazeMaterials.ultraThick(AppTheme.colorScheme.background2).then {
                                    alpha(blurAlpha)
                                    progressive(HazeProgressive.verticalGradient(
                                        startIntensity = 1f,
                                        endIntensity = 0f,
                                        easing = CubicBezierEasing(0.9f, 0f, 1f, 1f),
                                    ))
                                    blurEnabled(true)
                                },
                                performanceMode = if (features.highQualityBlur) HazePerformanceMode.Quality else HazePerformanceMode.Performance,
                            )
                        } else Modifier.verticalGradientBackground(
                            color = AppTheme.colorScheme.background2,
                            alpha = blurAlpha
                        )
                    )
                    .statusBarsPadding()
            ) {
                ScheduleTopAppBar(
                    termStartDate = uiState.termStartDate,
                    now = now.date,
                    dateSelectorState = dateSelectorState,
                    scheduleUpdatedAt = uiState.updatedAt,
                    onNotificationsClick = onNavigateToNotifications
                )

                DateSelectorPager(
                    state = dateSelectorState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = ScheduleSectionSpacing),
                    showGlance = blurTopAppBar,
                    hasIndicator = { uiState.materialAidConfig?.receptionOn(it)?.enabled == true },
                    modifier = Modifier
                        .fillMaxWidth()
                )
            }
        },
        bottomBar = {
            if (showGroups) {
                GroupTabs(
                    selectedGroup = uiState.selectedGroup,
                    groups = uiState.groups,
                    onSelect = onSelectGroup,
                    onClickSettings = onNavigateToGroups,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = LocalExternalPadding.current.calculateBottomPadding() + 10.dp
                        )
                        .navigationBarsPadding()
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            AnimatedContent(
                targetState = uiState.loading,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (features.blurEnabled) {
                            Modifier.hazeSource(hazeState)
                        } else Modifier
                    )
            ) { isLoading ->
                when {
                    isLoading -> LoadingContent()
                    uiState.scheduleState is ScheduleState.Dropped -> {
                        ScheduleDroppedContent(
                            onScheduleDropped = onScheduleDropped,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                    uiState.groups.isEmpty() -> {
                        GroupNotSelectedContent(
                            onNavigateToGroups = onNavigateToGroupsSearch,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                    uiState.scheduleState is ScheduleState.Failed -> {
                        FailedToLoadContent(modifier = Modifier.padding(innerPadding))
                    }
                    else -> {
                        HorizontalPager(
                            state = dateSelectorState.schedulePager,
                            beyondViewportPageCount = 1,
                            modifier = Modifier
                                .fillMaxSize()
                        ) { page ->
                            val scheduleDate = remember(page, dateSelectorState.anchorDate) {
                                calculateScheduleDate(page, dateSelectorState.anchorDate)
                            }

                            AnimatedContent(
                                targetState = uiState.scheduleState,
                            ) { scheduleState ->
                                when (scheduleState) {
                                    is ScheduleState.Loading -> LoadingContent()
                                    is ScheduleState.Success -> {
                                        val listState = rememberLazyListState()

                                        LaunchedEffect(listState, page) {
                                            snapshotFlow {
                                                listState.canScrollBackward to (dateSelectorState.schedulePager.settledPage == page)
                                            }
                                                .collectLatest { (canScroll, isCurrent) ->
                                                    if (isCurrent) blurTopAppBar = canScroll
                                                }
                                        }

                                        SuccessContent(
                                            materialAidConfig = uiState.materialAidConfig,
                                            innerPadding = innerPadding,
                                            state = listState,
                                            lessons = scheduleState.schedule.getDaySchedule(
                                                date = scheduleDate,
                                                termStartDate = uiState.termStartDate
                                            ),
                                            scheduleDate = scheduleDate,
                                            now = now,
                                            animationProgress = dateSelectorState.animatable.value,
                                            bellScheduleExpanded = bellScheduleExpanded,
                                            onBellScheduleExpandedChange = { bellScheduleExpanded = it },
                                            onNavigateToTeacher = onNavigateToTeacher
                                        )
                                    }
                                    else -> Unit
                                }
                            }
                        }
                    }
                }
            }

            Spacer(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .zIndex(1f)
                    .height(
                        maxOf(
                            innerPadding.calculateBottomPadding(),
                            LocalExternalPadding.current.calculateBottomPadding() +
                                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                        )
                    )
                    .then(
                        if (features.blurEnabled) {
                            Modifier.hazeBlur(
                                input = HazeInput.Sources(hazeState),
                                style = HazeMaterials.regular(AppTheme.colorScheme.background2).then {
                                    blurRadius(15.dp)
                                    progressive(
                                        HazeProgressive.verticalGradient(
                                            startIntensity = 0f,
                                            endIntensity = 1f,
                                            easing = EaseIn
                                        )
                                    )
                                    blurEnabled(features.highQualityBlur)
                                    alpha(if (isImeVisible) 0f else 1f)
                                },
                                performanceMode = if (features.highQualityBlur) {
                                    HazePerformanceMode.Quality
                                } else {
                                    HazePerformanceMode.Performance
                                }
                            )
                        } else Modifier.verticalGradientBackground(
                            color = AppTheme.colorScheme.background2,
                            fromBottom = true,
                            alpha = if (isImeVisible) 0f else 1f
                        )
                    )
            )
        }
    }
}

@Composable
private fun SuccessContent(
    materialAidConfig: ScheduleConfigDto?,
    lessons: List<Lesson>,
    scheduleDate: LocalDate,
    animationProgress: Float,
    now: LocalDateTime,
    state: LazyListState,
    innerPadding: PaddingValues,
    bellScheduleExpanded: Boolean,
    onBellScheduleExpandedChange: (Boolean) -> Unit,
    onNavigateToTeacher: (Teacher) -> Unit,
) {
    val locale = Locale.current
    val reception = remember(materialAidConfig, scheduleDate) {
        materialAidConfig?.receptionOn(scheduleDate)?.takeIf { it.enabled }
    }
    val theModifier = Modifier
        .alpha(
            getValueFromProgress(
                progress = animationProgress,
                min = 0.2f,
                max = 1f
            )
        )
        .scale(
            getValueFromProgress(
                progress = animationProgress,
                min = 0.95f,
                max = 1f
            )
        )

    if (lessons.isNotEmpty()) {
        val time by observeTime { 1.seconds }
        val timeZone = remember { TimeZone.currentSystemDefault() }
        val status = remember(lessons, scheduleDate, timeZone, time) {
            if (scheduleDate == now.date) {
                getScheduleStatus(
                    lessons = lessons,
                    now = now,
                    scheduleDate = scheduleDate,
                    timeZone = timeZone
                )
            } else null
        }

        MeasureComposable(
            composable = {
                Text(text = "0".repeat(5), style = MaterialTheme.typography.bodyLarge)
            }
        ) { minTimeSize ->
            val itemSpacing = 3.dp
            LazyColumn(
                state = state,
                verticalArrangement = Arrangement.spacedBy(itemSpacing),
                contentPadding = innerPadding + PaddingValues(bottom = 16.dp),
                modifier = theModifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                if (reception != null && materialAidConfig != null) {
                    item(key = "materialAid") {
                        MaterialAidNotice(
                            config = materialAidConfig,
                            reception = reception,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = ScheduleSectionSpacing - itemSpacing)
                        )
                    }
                }
                if (status != null) {
                    item {
                        val (stringRes, duration) = status
                        StatusBar(
                            text = stringResource(stringRes, formatStatusDuration(duration, locale)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }
                }

                itemsIndexed(
                    items = lessons
                ) { index, lesson ->
                    val data = remember(lesson, index, scheduleDate, now, minTimeSize) {
                        LessonVisualData(
                            isFirst = index == 0,
                            isLast = index == lessons.lastIndex,
                            isPassed = scheduleDate.atTime(lesson.endAt) <= now,
                            isOngoing = lesson.isOngoing(now, scheduleDate),
                            minTimeWidth = minTimeSize.width,
                            nextLessonStartTime = lessons.getOrNull(index + 1)?.startAt
                        )
                    }

                    LessonItem(
                        lesson = LessonItem.Student(lesson),
                        lessonDate = scheduleDate,
                        cardShape = AppCardDefaults.getVerticalListShape(
                            index = index,
                            size = lessons.size
                        ),
                        visualData = data,
                        onNavigateToTeacher = {
                            lesson.teacherFullName?.let { onNavigateToTeacher(Teacher(it)) }
                        },
                        modifier = Modifier
                    )
                }

                if (now.date.isMay9() || scheduleDate.isMay9()) {
                    item {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                        ) {
                            SleepyCatAnimation(isFireZ = true)
                        }
                    }
                }

                item {
                    BellSchedule(
                        listState = state,
                        expanded = bellScheduleExpanded,
                        onExpandedChange = onBellScheduleExpandedChange,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            }
        }
    } else {
        LazyColumn(
            state = state,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (reception != null) Arrangement.Top else Arrangement.Center,
            contentPadding = innerPadding + PaddingValues(
                start = 16.dp,
                top = if (reception != null) 0.dp else 16.dp,
                end = 16.dp,
                bottom = 16.dp
            ),
            modifier = theModifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            if (reception != null && materialAidConfig != null) {
                item(key = "materialAid") {
                    MaterialAidNotice(
                        config = materialAidConfig,
                        reception = reception,
                        modifier = Modifier.fillMaxWidth().padding(bottom = ScheduleSectionSpacing)
                    )
                }
            }
            item {
                SleepyCatAnimation(isFireZ = now.date.isMay9() || scheduleDate.isMay9())
            }
            item {
                Text(
                    text = stringResource(Res.string.feature_schedule_weekend),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.colorScheme.foreground1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .width(250.dp)
                        .padding(top = 20.dp)
                )
            }
            item {
                BellSchedule(
                    listState = state,
                    expanded = bellScheduleExpanded,
                    onExpandedChange = onBellScheduleExpandedChange,
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    LoadingIndicatorBox(
        modifier = Modifier
            .fillMaxSize()
    )
}

@Composable
private fun DeletedGroupDialog(
    deletedGroup: DeletedScheduleGroup,
    onDismissRequest: () -> Unit
) {
    AppAlertDialog(
        title = stringResource(Res.string.feature_schedule_groupDeleted),
        description = deletedGroup.groupName?.let {
            stringResource(Res.string.feature_schedule_groupDeleted_description_withName, it)
        } ?: stringResource(Res.string.feature_schedule_groupDeleted_description),
        onDismissRequest = onDismissRequest
    ) {
        AppContentButton(
            onClick = onDismissRequest,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(Res.string.ok))
        }
    }
}

@Composable
private fun FailedToLoadContent(
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        Icon(
            imageVector = Icons.CatInBox,
            contentDescription = null,
            tint = AppTheme.colorScheme.cat,
            modifier = Modifier
                .size(192.dp)
        )
        Text(
            text = stringResource(Res.string.feature_schedule_failedToLoadSchedule),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = AppTheme.colorScheme.foreground1,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .width(250.dp)
                .padding(top = 20.dp)
        )
    }
}

@Composable
private fun ScheduleDroppedContent(
    onScheduleDropped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = LocalExternalPadding.current.calculateBottomPadding())
    ) {
        LargeStatusCard(
            title = stringResource(Res.string.feature_schedule_dropped),
            subtitle = stringResource(Res.string.feature_schedule_dropped_description),
            action = stringResource(Res.string.feature_schedule_button_selectGroup),
            onClick = onScheduleDropped,
            icon = {
                Icon(
                    imageVector = Icons.WonderingCat,
                    contentDescription = null,
                    modifier = Modifier
                        .size(192.dp)
                )
            }
        )
    }
}

@Composable
private fun GroupNotSelectedContent(
    onNavigateToGroups: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = LocalExternalPadding.current.calculateBottomPadding())
    ) {
        LargeStatusCard(
            title = stringResource(Res.string.feature_schedule_selectGroup),
            subtitle = stringResource(Res.string.feature_schedule_selectGroup_description),
            action = stringResource(Res.string.feature_schedule_button_selectGroup),
            onClick = onNavigateToGroups,
            icon = {
                Icon(
                    imageVector = Icons.WonderingCat,
                    contentDescription = null,
                    modifier = Modifier
                        .size(192.dp)
                )
            }
        )
    }
}

private fun getValueFromProgress(progress: Float, min: Float, max: Float): Float {
    return min + (max - min) * progress
}

private fun LocalDate.isMay9(): Boolean = day == 9 && month == Month.MAY

private val ScheduleSectionSpacing = 10.dp
