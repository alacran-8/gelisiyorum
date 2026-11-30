package com.gunlukgelisim.app.ui.today

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.NotificationsPaused
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gunlukgelisim.app.data.BadgeDefinition
import com.gunlukgelisim.app.data.Category
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.data.FutureNote
import com.gunlukgelisim.app.data.FutureNoteSelector
import com.gunlukgelisim.app.data.RoutineType
import com.gunlukgelisim.app.ui.components.AnimatedStreakFlame
import com.gunlukgelisim.app.ui.components.AnimatedStreakNumber
import com.gunlukgelisim.app.ui.components.AppPermissionState
import com.gunlukgelisim.app.ui.components.ConfettiOverlay
import com.gunlukgelisim.app.ui.components.NoteComposeBottomSheet
import com.gunlukgelisim.app.ui.components.PermissionWarningCard
import com.gunlukgelisim.app.ui.components.ProgressRing
import com.gunlukgelisim.app.ui.components.WorkHoursDialog
import com.gunlukgelisim.app.ui.components.animateListItem
import com.gunlukgelisim.app.ui.components.findActivity
import com.gunlukgelisim.app.ui.components.listEntranceItem
import com.gunlukgelisim.app.ui.components.openExactAlarmSettings
import com.gunlukgelisim.app.ui.components.openNotificationSettings
import com.gunlukgelisim.app.ui.components.rememberConfirmHaptic
import com.gunlukgelisim.app.ui.components.rememberListEntrance
import com.gunlukgelisim.app.ui.components.rememberPermissionState
import com.gunlukgelisim.app.ui.components.rememberReduceMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    pendingWorkLogItemId: Int?,
    onConsumeWorkLogRequest: () -> Unit,
    pendingOpenMoodCard: Boolean,
    onConsumeMoodCardRequest: () -> Unit,
    onNavigateToRoutine: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var permissionRefresh by remember { mutableIntStateOf(0) }
    val permissionState = rememberPermissionState(permissionRefresh)

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionRefresh++
        if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val activity = context.findActivity()
            val canAskAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            if (!canAskAgain) {
                openNotificationSettings(context)
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    TodayContent(
        state = uiState,
        notificationPermissionGranted = permissionState.notificationGranted,
        exactAlarmPermissionGranted = permissionState.exactAlarmGranted,
        onRequestNotificationPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                openNotificationSettings(context)
            }
        },
        onOpenExactAlarmSettings = { openExactAlarmSettings(context) },
        onSelectDate = viewModel::selectDate,
        onReturnToToday = viewModel::returnToToday,
        onToggleMuteToday = viewModel::toggleMuteToday,
        onToggleTask = { itemId, completed -> viewModel.toggleTask(itemId, completed) },
        onScheduleToggleTask = viewModel::scheduleToggleTask,
        onCancelPendingToggle = viewModel::cancelPendingToggle,
        onLogWorkHours = viewModel::logWorkHours,
        onSaveMood = viewModel::saveDailyMood,
        onDismissBadgeCelebration = viewModel::dismissBadgeCelebration,
        onMarkDayCelebrated = viewModel::markDayCelebrated,
        onSaveFutureNote = viewModel::saveFutureNote,
        onDeleteFutureNote = viewModel::deleteFutureNote,
        onRestoreFutureNote = viewModel::restoreFutureNote,
        onMarkFutureNoteDelivered = viewModel::markFutureNoteDelivered,
        onToggleFutureNoteFavorite = viewModel::toggleFutureNoteFavorite,
        onNavigateToRoutine = onNavigateToRoutine,
        pendingWorkLogItemId = pendingWorkLogItemId,
        onConsumeWorkLogRequest = onConsumeWorkLogRequest,
        pendingOpenMoodCard = pendingOpenMoodCard,
        onConsumeMoodCardRequest = onConsumeMoodCardRequest,
        modifier = modifier
    )
}

@Composable
internal fun TodayContent(
    state: TodayUiState,
    notificationPermissionGranted: Boolean,
    exactAlarmPermissionGranted: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onToggleTask: (Int, Boolean) -> Unit,
    onLogWorkHours: (Int, Float) -> Unit,
    modifier: Modifier = Modifier,
    onScheduleToggleTask: (LocalDate, Int, Boolean, Long) -> Unit = { _, itemId, completed, _ ->
        onToggleTask(itemId, completed)
    },
    onCancelPendingToggle: (LocalDate, Int) -> Unit = { _, _ -> },
    onSaveMood: (Int, Int, String?) -> Unit = { _, _, _ -> },
    onDismissBadgeCelebration: (String) -> Unit = {},
    onMarkDayCelebrated: (String) -> Unit = {},
    onSaveFutureNote: (FutureNote) -> Unit = {},
    onDeleteFutureNote: (FutureNote) -> Unit = {},
    onRestoreFutureNote: (FutureNote) -> Unit = {},
    onMarkFutureNoteDelivered: (Int) -> Unit = {},
    onToggleFutureNoteFavorite: (FutureNote) -> Unit = {},
    onSelectDate: (LocalDate) -> Unit = {},
    onReturnToToday: () -> Unit = {},
    onToggleMuteToday: () -> Unit = {},
    onNavigateToRoutine: () -> Unit = {},
    pendingWorkLogItemId: Int? = null,
    onConsumeWorkLogRequest: () -> Unit = {},
    pendingOpenMoodCard: Boolean = false,
    onConsumeMoodCardRequest: () -> Unit = {}
) {
    val permissionState = AppPermissionState(
        notificationGranted = notificationPermissionGranted,
        exactAlarmGranted = exactAlarmPermissionGranted
    )
    val confirmHaptic = rememberConfirmHaptic()
    val reduceMotion = rememberReduceMotion()
    val animationsEnabled = !reduceMotion
    val listState = rememberLazyListState()
    val entrance = rememberListEntrance(reduceMotion)
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var workLogDialogTask by remember { mutableStateOf<TodayTaskItem?>(null) }
    var completedExpanded by remember(state.date) { mutableStateOf(false) }
    var forceShowMoodCard by remember(state.date) { mutableStateOf(false) }
    var showNoteComposeSheet by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<FutureNote?>(null) }
    var showConfetti by remember(state.todayDate) { mutableStateOf(false) }
    var prevAllDoneForToday by remember(state.todayDate) { mutableStateOf<Boolean?>(null) }

    val deleteNoteWithUndo: (FutureNote) -> Unit = { target ->
        onDeleteFutureNote(target)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Not silindi",
                actionLabel = "Geri al",
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                onRestoreFutureNote(target)
            }
        }
    }

    val handleToggleWithHaptic: (Int, Boolean) -> Unit = { itemId, completed ->
        if (completed) {
            confirmHaptic()
        }
        onScheduleToggleTask(state.date, itemId, completed, 0L)
    }

    // Tüm görevler bugünün içinde yeni tamamlandıysa bir kez konfeti kutlaması tetikle
    LaunchedEffect(
        state.isLoading,
        state.isToday,
        state.completedCount,
        state.totalCount,
        state.celebratedDate,
        reduceMotion
    ) {
        if (state.isLoading || !state.isToday) return@LaunchedEffect
        val allDoneNow = state.totalCount > 0 && state.completedCount >= state.totalCount
        val todayStr = state.todayDate.toStorageString()
        if (prevAllDoneForToday == false && allDoneNow && state.celebratedDate != todayStr) {
            onMarkDayCelebrated(todayStr)
            if (!reduceMotion) {
                showConfetti = true
            }
        }
        prevAllDoneForToday = allDoneNow
    }

    // Bildirimden çalışma saati diyaloğu açma isteği geldiğinde yakala
    LaunchedEffect(pendingWorkLogItemId, state.isLoading, state.isToday, state.tasks) {
        val targetId = pendingWorkLogItemId ?: return@LaunchedEffect
        if (state.isLoading || !state.isToday) return@LaunchedEffect
        val targetTask = state.tasks.firstOrNull { it.routine.id == targetId }
            ?: state.tasks.firstOrNull { it.routine.type == RoutineType.WORK_LOG }
        if (targetTask != null) {
            workLogDialogTask = targetTask
        }
        onConsumeWorkLogRequest()
    }

    // Gün sonu bildiriminden "Günü değerlendir" ile açıldığında ruh hali kartını göster
    LaunchedEffect(pendingOpenMoodCard, state.isLoading, state.isToday) {
        if (!pendingOpenMoodCard || state.isLoading || !state.isToday) return@LaunchedEffect
        forceShowMoodCard = true
        listState.animateScrollToItem(0)
        onConsumeMoodCardRequest()
    }

    if (state.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val featuredNextUp = if (state.isToday) state.nextUpTask else null
    val pendingTasks = remember(state.tasks, featuredNextUp) {
        val featuredId = featuredNextUp?.routine?.id
        state.tasks.filter { !it.isCompleted && it.routine.id != featuredId }
    }
    val completedTasks = remember(state.tasks) {
        state.tasks.filter { it.isCompleted }
    }
    val allTasksCompletedToday = state.isToday && state.totalCount > 0 && state.completedCount >= state.totalCount

    val confettiColors = listOf(
        MaterialTheme.colorScheme.primary,
        Category.BESLENME.themedColor(),
        Category.HAREKET.themedColor(),
        Category.IS.themedColor(),
        Category.OZEL.themedColor()
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            var entranceIdx = 0

            item(key = "header") {
                val idx = entranceIdx++
                TodayHeader(
                    dateLabel = state.dateLabel,
                    greeting = state.greeting,
                    isToday = state.isToday,
                    isMutedToday = state.isMutedToday,
                    onReturnToToday = onReturnToToday,
                    onToggleMuteToday = onToggleMuteToday,
                    modifier = Modifier
                        .animateListItem(this, reduceMotion)
                        .listEntranceItem(entrance, idx)
                )
            }

            if (state.showNotesOnToday && state.isToday) {
                item(key = "self_note") {
                    val idx = entranceIdx++
                    SelfNoteCard(
                        todayDate = state.todayDate,
                        dueNotes = state.dueFutureNotes,
                        rotationNotes = state.rotationFutureNotes,
                        reduceMotion = reduceMotion,
                        onMarkDelivered = onMarkFutureNoteDelivered,
                        onToggleFavorite = onToggleFutureNoteFavorite,
                        onEditNote = { note ->
                            editingNote = note
                            showNoteComposeSheet = true
                        },
                        onDeleteNote = deleteNoteWithUndo,
                        onComposeNewNote = {
                            editingNote = null
                            showNoteComposeSheet = true
                        },
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            }

            if (state.weekDays.isNotEmpty()) {
                item(key = "week_strip") {
                    val idx = entranceIdx++
                    WeeklyDateStrip(
                        days = state.weekDays,
                        onSelectDate = onSelectDate,
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            }

            if (state.isMutedToday) {
                item(key = "muted_banner") {
                    val idx = entranceIdx++
                    MutedTodayBanner(
                        onUnmute = onToggleMuteToday,
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            }

            if (!permissionState.allGranted) {
                item(key = "permission_warning") {
                    val idx = entranceIdx++
                    PermissionWarningCard(
                        permissionState = permissionState,
                        onRequestNotification = onRequestNotificationPermission,
                        onOpenExactAlarm = onOpenExactAlarmSettings,
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            }

            state.celebrationBadge?.let { badge ->
                item(key = "badge_celebration_${badge.id}") {
                    val idx = entranceIdx++
                    BadgeCelebrationCard(
                        badge = badge,
                        reduceMotion = reduceMotion,
                        onDismiss = { onDismissBadgeCelebration(badge.id) },
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            }

            item(key = "hero_summary") {
                val idx = entranceIdx++
                TodaySummaryCard(
                    date = state.date,
                    isToday = state.isToday,
                    completed = state.completedCount,
                    total = state.totalCount,
                    streak = state.currentStreak,
                    reduceMotion = reduceMotion,
                    modifier = Modifier
                        .animateListItem(this, reduceMotion)
                        .listEntranceItem(entrance, idx)
                )
            }

            if (allTasksCompletedToday) {
                item(key = "all_done_celebration") {
                    val idx = entranceIdx++
                    DayCompleteCelebrationCard(
                        totalCount = state.totalCount,
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            }

            if (state.showMoodCard || forceShowMoodCard) {
                item(key = "daily_mood") {
                    val idx = entranceIdx++
                    DailyMoodCard(
                        date = state.date,
                        isToday = state.isToday,
                        savedMood = state.dailyMood,
                        forceExpanded = forceShowMoodCard,
                        onSave = { mood, energy, note ->
                            confirmHaptic()
                            onSaveMood(mood, energy, note)
                            forceShowMoodCard = false
                        },
                        onWriteFutureNote = {
                            editingNote = null
                            showNoteComposeSheet = true
                        },
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            }

            if (featuredNextUp != null) {
                item(key = "featured_next_up") {
                    val idx = entranceIdx++
                    FeaturedNextUpCard(
                        task = featuredNextUp,
                        relativeTimeLabel = state.nextUpRelativeTime,
                        onCompleteNormal = {
                            handleToggleWithHaptic(featuredNextUp.routine.id, true)
                        },
                        onOpenWorkDialog = {
                            workLogDialogTask = featuredNextUp
                        },
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            }

            if (state.tasks.isEmpty()) {
                item(key = "empty_today") {
                    val idx = entranceIdx++
                    EmptyDayCard(
                        isToday = state.isToday,
                        hasAnyEnabledRoutines = state.hasAnyEnabledRoutines,
                        onAddRoutine = onNavigateToRoutine,
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            } else {
                if (pendingTasks.isNotEmpty()) {
                    item(key = "pending_header") {
                        val idx = entranceIdx++
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateListItem(this, reduceMotion)
                                .listEntranceItem(entrance, idx)
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    featuredNextUp != null -> "Diğer bekleyenler"
                                    state.isToday -> "Bekleyen görevler"
                                    else -> "Tamamlanmayanlar"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${pendingTasks.size} görev",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val pendingBaseIdx = entranceIdx
                    entranceIdx += pendingTasks.size
                    itemsIndexed(
                        items = pendingTasks,
                        key = { _, it -> "pending_${state.date}_${it.routine.id}" }
                    ) { offset, task ->
                        val itemMod = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, pendingBaseIdx + offset)
                        if (task.routine.type == RoutineType.WORK_LOG) {
                            WorkLogTaskCard(
                                task = task,
                                goalHours = state.dailyWorkGoalHours,
                                animationsEnabled = animationsEnabled,
                                onOpenDialog = { workLogDialogTask = task },
                                modifier = itemMod
                            )
                        } else {
                            NormalTaskCard(
                                date = state.date,
                                task = task,
                                reduceMotion = reduceMotion,
                                onConfirmHaptic = confirmHaptic,
                                onScheduleToggle = onScheduleToggleTask,
                                onCancelPendingToggle = onCancelPendingToggle,
                                modifier = itemMod
                            )
                        }
                    }
                }

                if (completedTasks.isNotEmpty()) {
                    item(key = "completed_section") {
                        val idx = entranceIdx++
                        CollapsibleCompletedSection(
                            date = state.date,
                            tasks = completedTasks,
                            expanded = completedExpanded,
                            reduceMotion = reduceMotion,
                            onToggleExpanded = { completedExpanded = !completedExpanded },
                            onScheduleUncheck = { targetDate, itemId, delayMs ->
                                onScheduleToggleTask(targetDate, itemId, false, delayMs)
                            },
                            onCancelPendingToggle = onCancelPendingToggle,
                            onOpenWorkDialog = { task -> workLogDialogTask = task },
                            modifier = Modifier
                                .animateListItem(this, reduceMotion)
                                .listEntranceItem(entrance, idx)
                        )
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (showConfetti && !reduceMotion) {
            ConfettiOverlay(
                colors = confettiColors,
                onFinished = { showConfetti = false },
                modifier = Modifier.fillMaxSize()
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }

    workLogDialogTask?.let { activeTask ->
        WorkHoursDialog(
            title = activeTask.routine.title,
            initialHours = activeTask.workHours,
            goalHours = state.dailyWorkGoalHours,
            onDismiss = { workLogDialogTask = null },
            onConfirm = { hours ->
                confirmHaptic()
                onLogWorkHours(activeTask.routine.id, hours)
                workLogDialogTask = null
            }
        )
    }

    if (showNoteComposeSheet) {
        NoteComposeBottomSheet(
            initialNote = editingNote,
            todayDate = state.todayDate,
            onDismiss = {
                showNoteComposeSheet = false
                editingNote = null
            },
            onSave = { savedNote ->
                confirmHaptic()
                onSaveFutureNote(savedNote)
            }
        )
    }
}

@Composable
private fun TodayHeader(
    dateLabel: String,
    greeting: String,
    isToday: Boolean,
    isMutedToday: Boolean,
    onReturnToToday: () -> Unit,
    onToggleMuteToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = greeting,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!isToday) {
                TextButton(
                    onClick = onReturnToToday,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Bugüne dön",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (isMutedToday) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
            ) {
                IconButton(
                    onClick = onToggleMuteToday,
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = if (isMutedToday) {
                            Icons.Rounded.NotificationsPaused
                        } else {
                            Icons.Rounded.NotificationsNone
                        },
                        contentDescription = if (isMutedToday) {
                            "Bugün hatırlatmaları aç"
                        } else {
                            "Bugün hatırlatmaları sustur"
                        },
                        tint = if (isMutedToday) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun SelfNoteCard(
    todayDate: LocalDate,
    dueNotes: List<FutureNote>,
    rotationNotes: List<FutureNote>,
    reduceMotion: Boolean,
    onMarkDelivered: (Int) -> Unit,
    onToggleFavorite: (FutureNote) -> Unit,
    onEditNote: (FutureNote) -> Unit,
    onDeleteNote: (FutureNote) -> Unit,
    onComposeNewNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (dueNotes.isNotEmpty()) {
        var currentIndex by remember(todayDate, dueNotes.size) { mutableIntStateOf(0) }
        var slideDirection by remember(todayDate) { mutableIntStateOf(1) }
        val safeIndex = currentIndex.coerceIn(0, dueNotes.lastIndex)
        val activeNote = dueNotes[safeIndex]
        var menuExpanded by remember(activeNote.id) { mutableStateOf(false) }

        LaunchedEffect(activeNote.id, activeNote.delivered) {
            if (!activeNote.delivered) {
                onMarkDelivered(activeNote.id)
            }
        }

        val writtenLabel = remember(activeNote.createdAt) {
            "${DateUtils.formatTurkishDateWithLocative(activeNote.createdLocalDate())} yazdın"
        }

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 10.dp, top = 14.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MailOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Geçmişteki senden bir not",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (dueNotes.size > 1) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${safeIndex + 1}/${dueNotes.size}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = activeNote,
                    transitionSpec = {
                        if (reduceMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            val dir = if (slideDirection >= 0) 1 else -1
                            (slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { dir * it / 5 } +
                                fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { -dir * it / 5 } +
                                    fadeOut(tween(140)))
                        }
                    },
                    label = "delivered_note_content"
                ) { currentNote ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = currentNote.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = writtenLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dueNotes.size > 1) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    slideDirection = -1
                                    currentIndex = if (safeIndex > 0) safeIndex - 1 else dueNotes.lastIndex
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = "Önceki not",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    slideDirection = 1
                                    currentIndex = (safeIndex + 1) % dueNotes.size
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Sonraki not",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Kendine not",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SelfNoteActionsRow(
                        note = activeNote,
                        menuExpanded = menuExpanded,
                        onMenuExpandedChange = { menuExpanded = it },
                        onToggleFavorite = { onToggleFavorite(activeNote) },
                        onComposeNewNote = onComposeNewNote,
                        onEdit = {
                            menuExpanded = false
                            onEditNote(activeNote)
                        },
                        onDelete = {
                            menuExpanded = false
                            onDeleteNote(activeNote)
                        }
                    )
                }
            }
        }
        return
    }

    val rotationNote = remember(rotationNotes, todayDate) {
        FutureNoteSelector.rotationNoteForDate(rotationNotes, todayDate)
    }

    if (rotationNote != null) {
        var menuExpanded by remember(rotationNote.id) { mutableStateOf(false) }
        val authorDateLabel = remember(rotationNote.createdAt) {
            "— Sen, ${DateUtils.formatTurkishDayMonthYear(rotationNote.createdLocalDate())}"
        }

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 10.dp, top = 14.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(20.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = rotationNote.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = authorDateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kendine not",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    SelfNoteActionsRow(
                        note = rotationNote,
                        menuExpanded = menuExpanded,
                        onMenuExpandedChange = { menuExpanded = it },
                        onToggleFavorite = { onToggleFavorite(rotationNote) },
                        onComposeNewNote = onComposeNewNote,
                        onEdit = {
                            menuExpanded = false
                            onEditNote(rotationNote)
                        },
                        onDelete = {
                            menuExpanded = false
                            onDeleteNote(rotationNote)
                        }
                    )
                }
            }
        }
        return
    }

    // Boş durum
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EditNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Kendine not",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Gelecekteki kendine bir not yaz. Zor bir günde sana iyi gelecek.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FilledTonalButton(
                onClick = onComposeNewNote,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "Not yaz",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun SelfNoteActionsRow(
    note: FutureNote,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onToggleFavorite: () -> Unit,
    onComposeNewNote: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = if (note.favorite) {
                    Icons.Rounded.Favorite
                } else {
                    Icons.Rounded.FavoriteBorder
                },
                contentDescription = if (note.favorite) {
                    "Favorilerden çıkar"
                } else {
                    "Favorilere ekle"
                },
                tint = if (note.favorite) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(18.dp)
            )
        }

        IconButton(
            onClick = onComposeNewNote,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Yeni not yaz",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
        }

        Box {
            IconButton(
                onClick = { onMenuExpandedChange(true) },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Not seçenekleri",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { onMenuExpandedChange(false) }
            ) {
                DropdownMenuItem(
                    text = { Text("Düzenle") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onEdit
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Sil",
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onDelete
                )
            }
        }
    }
}

@Composable
private fun DayCompleteCelebrationCard(
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Bugün tamam",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Bugünkü $totalCount etkin görevinin tamamını bitirdin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WeeklyDateStrip(
    days: List<WeekDayItem>,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        days.forEach { day ->
            val containerColor = when {
                day.isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            }
            val dayNameColor = when {
                day.isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                day.isToday -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val dayNumberColor = when {
                day.isSelected -> MaterialTheme.colorScheme.onPrimary
                day.isToday -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            }
            val ringTrackColor = if (day.isSelected) {
                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
            }
            val ringProgressColor = if (day.isSelected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.primary
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(15.dp))
                    .clickable { onSelectDate(day.date) },
                shape = RoundedCornerShape(15.dp),
                color = containerColor,
                border = if (!day.isSelected && day.isToday) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                } else {
                    null
                }
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = day.shortDayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = dayNameColor,
                        maxLines = 1
                    )
                    Text(
                        text = day.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = dayNumberColor,
                        maxLines = 1
                    )
                    DayCompletionIndicator(
                        ratio = day.completionRatio,
                        hasScheduledTasks = day.hasScheduledTasks,
                        trackColor = ringTrackColor,
                        progressColor = ringProgressColor
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCompletionIndicator(
    ratio: Float,
    hasScheduledTasks: Boolean,
    trackColor: Color,
    progressColor: Color
) {
    Canvas(modifier = Modifier.size(16.dp)) {
        if (!hasScheduledTasks) {
            drawCircle(
                color = trackColor,
                radius = 2.2.dp.toPx(),
                center = center
            )
            return@Canvas
        }

        val strokePx = 2.2.dp.toPx()
        val inset = strokePx / 2f
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )

        val clamped = ratio.coerceIn(0f, 1f)
        if (clamped > 0f) {
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = clamped * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        if (clamped >= 1f) {
            drawCircle(
                color = progressColor,
                radius = 2.4.dp.toPx(),
                center = center
            )
        }
    }
}

@Composable
private fun BadgeCelebrationCard(
    badge: BadgeDefinition,
    reduceMotion: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconScale = remember(badge.id, reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
    val iconRotation = remember(badge.id, reduceMotion) { Animatable(if (reduceMotion) 0f else -20f) }
    val ring1Progress = remember(badge.id, reduceMotion) { Animatable(0f) }
    val ring2Progress = remember(badge.id, reduceMotion) { Animatable(0f) }

    LaunchedEffect(badge.id, reduceMotion) {
        if (reduceMotion) {
            iconScale.snapTo(1f)
            iconRotation.snapTo(0f)
            ring1Progress.snapTo(0f)
            ring2Progress.snapTo(0f)
        } else {
            val scaleJob = launch {
                iconScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.58f,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            val rotJob = launch {
                iconRotation.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.65f,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            val ring1Job = launch {
                ring1Progress.snapTo(0f)
                ring1Progress.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
                ring1Progress.snapTo(0f)
            }
            val ring2Job = launch {
                delay(240L)
                ring2Progress.snapTo(0f)
                ring2Progress.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
                ring2Progress.snapTo(0f)
            }
            scaleJob.join()
            rotJob.join()
            ring1Job.join()
            ring2Job.join()
        }
    }

    val ringColor = MaterialTheme.colorScheme.primary

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val baseR = 23.dp.toPx()
                    val maxExpand = 12.dp.toPx()
                    listOf(ring1Progress.value, ring2Progress.value).forEach { p ->
                        if (p > 0f && p < 1f) {
                            drawCircle(
                                color = ringColor.copy(alpha = (1f - p) * 0.65f),
                                radius = baseR + maxExpand * p,
                                center = center,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .graphicsLayer {
                            scaleX = iconScale.value
                            scaleY = iconScale.value
                            rotationZ = iconRotation.value
                        }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = badge.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Yeni rozet",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = badge.celebrationText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Tüm rozetlerini İstatistik sekmesinde görebilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Kapat",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun MutedTodayBanner(
    onUnmute: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsPaused,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Bugün hatırlatmalar sessizde",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            TextButton(
                onClick = onUnmute,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Aç",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun TodaySummaryCard(
    date: LocalDate,
    isToday: Boolean,
    completed: Int,
    total: Int,
    streak: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val ratio = if (total > 0) completed.toFloat() / total.toFloat() else 0f
    val allCompleted = total > 0 && completed >= total

    val statusHeadline = when {
        total == 0 -> if (isToday) "Bugün dinlenme günü" else "Planlı görev yok"
        allCompleted -> if (isToday) "Bugünü tamamladın" else "Günü tamamladın"
        ratio >= 0.8f -> "Hedefe ulaştın"
        !isToday -> "Geçmiş gün kaydı"
        ratio >= 0.4f -> "Güzel gidiyorsun"
        completed > 0 -> "İyi bir başlangıç"
        else -> "Güne hazır mısın?"
    }
    val statusSubtitle = when {
        total == 0 -> "Bu gün için planlanmış görev bulunmuyor."
        allCompleted -> if (isToday) {
            "Bugünkü tüm rutinlerini eksiksiz bitirdin."
        } else {
            "Bu günün tüm görevleri tamamlanmış."
        }
        ratio >= 0.8f -> "%80 eşiği geçildi, günlük serin güvende."
        !isToday -> "Unuttuğun görevleri buradan işaretleyip düzeltebilirsin."
        else -> "Seriyi korumak için görevlerin en az %80'ini tamamla."
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (allCompleted) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = if (allCompleted) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProgressRing(
                completed = completed,
                total = total,
                size = 118.dp,
                strokeWidth = 11.dp,
                animationsEnabled = !reduceMotion,
                resetKey = date
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        AnimatedStreakFlame(
                            streak = streak,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            iconSize = 16.dp,
                            reduceMotion = reduceMotion
                        )
                        AnimatedStreakNumber(
                            streak = streak,
                            suffix = " gün seri",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            reduceMotion = reduceMotion
                        )
                    }
                }

                Text(
                    text = statusHeadline,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = statusSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FeaturedNextUpCard(
    task: TodayTaskItem,
    relativeTimeLabel: String?,
    onCompleteNormal: () -> Unit,
    onOpenWorkDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val itemIcon = task.routine.displayIcon()
    val itemColor = task.routine.displayThemedColor()
    val isWorkLog = task.routine.type == RoutineType.WORK_LOG

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "Sıradaki",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = buildString {
                            append(task.routine.formattedTime())
                            if (!relativeTimeLabel.isNullOrBlank()) {
                                append(" · ")
                                append(relativeTimeLabel)
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(itemColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = itemIcon,
                        contentDescription = task.routine.category.displayName,
                        tint = itemColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = task.routine.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (task.routine.note.isNotBlank()) {
                        Text(
                            text = task.routine.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Button(
                onClick = if (isWorkLog) onOpenWorkDialog else onCompleteNormal,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = if (isWorkLog) Icons.Rounded.Edit else Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (isWorkLog) "Saat gir" else "Tamamla",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun EmptyDayCard(
    isToday: Boolean,
    hasAnyEnabledRoutines: Boolean,
    onAddRoutine: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EventAvailable,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = if (isToday) "Bugün için planlı görev yok" else "Bu gün için planlı görev yok",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (!hasAnyEnabledRoutines) {
                    "Henüz etkin bir rutin görevin yok. Günlük düzenini başlatmak için ilk rutinini ekleyebilirsin."
                } else {
                    "Mevcut rutinlerinin hiçbiri bu güne atanmamış. Rutin sekmesinden yeni görev ekleyebilir veya tekrar günlerini güncelleyebilirsin."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onAddRoutine,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("Rutin ekle")
            }
        }
    }
}

@Composable
private fun CollapsibleCompletedSection(
    date: LocalDate,
    tasks: List<TodayTaskItem>,
    expanded: Boolean,
    reduceMotion: Boolean,
    onToggleExpanded: () -> Unit,
    onScheduleUncheck: (LocalDate, Int, Long) -> Unit,
    onCancelPendingToggle: (LocalDate, Int) -> Unit,
    onOpenWorkDialog: (TodayTaskItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = !reduceMotion
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 220 else 0),
        label = "completed_chevron"
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleExpanded),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "Tamamlananlar (${tasks.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Daralt" else "Genişlet",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = if (animationsEnabled) expandVertically() + fadeIn() else EnterTransition.None,
            exit = if (animationsEnabled) shrinkVertically() + fadeOut() else ExitTransition.None
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tasks.forEach { task ->
                    key(date, task.routine.id) {
                        CompactCompletedTaskCard(
                            date = date,
                            task = task,
                            reduceMotion = reduceMotion,
                            onOpenWorkDialog = { onOpenWorkDialog(task) },
                            onScheduleUncheck = { targetDate, delayMs ->
                                onScheduleUncheck(targetDate, task.routine.id, delayMs)
                            },
                            onCancelPendingToggle = { targetDate ->
                                onCancelPendingToggle(targetDate, task.routine.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactCompletedTaskCard(
    date: LocalDate,
    task: TodayTaskItem,
    reduceMotion: Boolean,
    onOpenWorkDialog: () -> Unit,
    onScheduleUncheck: (LocalDate, Long) -> Unit,
    onCancelPendingToggle: (LocalDate) -> Unit
) {
    val itemIcon = task.routine.displayIcon()
    val itemColor = task.routine.displayThemedColor()
    val scope = rememberCoroutineScope()

    var visualDone by remember(date, task.routine.id, task.isCompleted) { mutableStateOf(task.isCompleted) }
    var animJob by remember(date, task.routine.id) { mutableStateOf<Job?>(null) }
    val rowScale = remember(date, task.routine.id) { Animatable(1f) }
    val checkScale = remember(date, task.routine.id) { Animatable(1f) }
    val strikeProgress by animateFloatAsState(
        targetValue = if (visualDone) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(220, easing = FastOutSlowInEasing),
        label = "completed_strike"
    )
    val titleColor by animateColorAsState(
        targetValue = if (visualDone) {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = if (reduceMotion) tween(0) else tween(220),
        label = "completed_title_color"
    )
    val checkBg by animateColorAsState(
        targetValue = if (visualDone) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = if (reduceMotion) tween(0) else tween(200),
        label = "completed_check_bg"
    )

    val triggerClick: () -> Unit = {
        if (task.routine.type == RoutineType.WORK_LOG) {
            onOpenWorkDialog()
        } else {
            val targetDone = !visualDone
            visualDone = targetDone
            if (reduceMotion) {
                if (!targetDone) {
                    onScheduleUncheck(date, 0L)
                } else {
                    onCancelPendingToggle(date)
                }
            } else {
                animJob?.cancel()
                if (!targetDone) {
                    onScheduleUncheck(date, 240L)
                } else {
                    onCancelPendingToggle(date)
                }
                animJob = scope.launch {
                    launch {
                        rowScale.animateTo(0.98f, tween(90, easing = FastOutSlowInEasing))
                        rowScale.animateTo(1f, tween(130, easing = FastOutSlowInEasing))
                    }
                    launch {
                        checkScale.animateTo(if (targetDone) 1.1f else 0.82f, tween(100))
                        checkScale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium))
                    }
                }
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = rowScale.value
                scaleY = rowScale.value
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = triggerClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(itemColor.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = itemIcon,
                    contentDescription = task.routine.category.displayName,
                    tint = itemColor.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                AnimatedStrikethroughText(
                    text = task.routine.title,
                    strikeProgress = if (reduceMotion) (if (visualDone) 1f else 0f) else strikeProgress,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = titleColor,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = task.routine.formattedTime(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    if (task.routine.type == RoutineType.WORK_LOG && task.workHours > 0f) {
                        Text(
                            text = "· ${DateUtils.formatHoursTr(task.workHours)} sa",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = itemColor.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer {
                        scaleX = checkScale.value
                        scaleY = checkScale.value
                    }
                    .clip(CircleShape)
                    .background(checkBg),
                contentAlignment = Alignment.Center
            ) {
                if (visualDone) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Tamamlandı",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NormalTaskCard(
    date: LocalDate,
    task: TodayTaskItem,
    reduceMotion: Boolean,
    onConfirmHaptic: () -> Unit,
    onScheduleToggle: (LocalDate, Int, Boolean, Long) -> Unit,
    onCancelPendingToggle: (LocalDate, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemIcon = task.routine.displayIcon()
    val itemColor = task.routine.displayThemedColor()
    val scope = rememberCoroutineScope()

    var visualDone by remember(date, task.routine.id, task.isCompleted) { mutableStateOf(task.isCompleted) }
    var animJob by remember(date, task.routine.id) { mutableStateOf<Job?>(null) }

    val rowScale = remember(date, task.routine.id) { Animatable(1f) }
    val checkScale = remember(date, task.routine.id) { Animatable(1f) }

    val animDuration = if (reduceMotion) 0 else 240
    val containerColor by animateColorAsState(
        targetValue = if (visualDone) {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(animDuration),
        label = "card_bg"
    )
    val checkBg by animateColorAsState(
        targetValue = if (visualDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(animDuration),
        label = "check_bg"
    )
    val titleColor by animateColorAsState(
        targetValue = if (visualDone) {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(animDuration),
        label = "title_color"
    )
    val strikeProgress by animateFloatAsState(
        targetValue = if (visualDone) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(260, easing = FastOutSlowInEasing),
        label = "task_strike"
    )

    val handleClick: () -> Unit = {
        val targetDone = !visualDone
        if (targetDone) {
            onConfirmHaptic()
        }
        visualDone = targetDone
        if (reduceMotion) {
            if (targetDone != task.isCompleted) {
                onScheduleToggle(date, task.routine.id, targetDone, 0L)
            } else {
                onCancelPendingToggle(date, task.routine.id)
            }
        } else {
            animJob?.cancel()
            // Yazma işini ViewModel kapsamına (seçili tarihle birlikte) devret;
            // animasyon sırasında sekme/gün değişse bile doğru tarihe işlenir
            if (targetDone != task.isCompleted) {
                onScheduleToggle(date, task.routine.id, targetDone, 310L)
            } else {
                onCancelPendingToggle(date, task.routine.id)
            }
            animJob = scope.launch {
                // Satır 0.98 ölçeğe inip geri gelir
                launch {
                    rowScale.animateTo(0.98f, tween(95, easing = FastOutSlowInEasing))
                    rowScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium))
                }
                // Onay kutusu spring ile 0.8 -> 1.1 -> 1 ölçeklenir
                launch {
                    if (targetDone) {
                        checkScale.snapTo(0.8f)
                        checkScale.animateTo(1.1f, tween(120, easing = FastOutSlowInEasing))
                        checkScale.animateTo(
                            1f,
                            spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
                        )
                    } else {
                        checkScale.animateTo(0.84f, tween(90))
                        checkScale.animateTo(
                            1f,
                            spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium)
                        )
                    }
                }
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = rowScale.value
                scaleY = rowScale.value
            }
            .clip(RoundedCornerShape(18.dp))
            .semantics(mergeDescendants = true) {
                stateDescription = if (visualDone) "Tamamlandı" else "Tamamlanmadı"
            }
            .clickable(
                role = Role.Checkbox,
                onClickLabel = if (visualDone) {
                    "Tamamlandı işaretini kaldır"
                } else {
                    "Tamamlandı olarak işaretle"
                },
                onClick = handleClick
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(itemColor.copy(alpha = if (visualDone) 0.10f else 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = itemIcon,
                    contentDescription = task.routine.category.displayName,
                    tint = itemColor.copy(alpha = if (visualDone) 0.55f else 1f),
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = task.routine.formattedTime(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedStrikethroughText(
                    text = task.routine.title,
                    strikeProgress = if (reduceMotion) (if (visualDone) 1f else 0f) else strikeProgress,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                    maxLines = 2
                )

                if (task.routine.note.isNotBlank()) {
                    Text(
                        text = task.routine.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .graphicsLayer {
                        scaleX = checkScale.value
                        scaleY = checkScale.value
                    }
                    .clip(CircleShape)
                    .background(checkBg),
                contentAlignment = Alignment.Center
            ) {
                if (visualDone) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedStrikethroughText(
    text: String,
    strikeProgress: Float,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    maxLines: Int,
    fontWeight: FontWeight? = null
) {
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = text,
        style = style,
        fontWeight = fontWeight,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { layoutResult = it },
        modifier = Modifier.drawWithContent {
            drawContent()
            val progress = strikeProgress.coerceIn(0f, 1f)
            val layout = layoutResult
            if (progress > 0f && layout != null && layout.lineCount > 0) {
                val totalWidth = (0 until layout.lineCount).sumOf { line ->
                    (layout.getLineRight(line) - layout.getLineLeft(line)).toDouble()
                }.toFloat().coerceAtLeast(1f)
                var remaining = totalWidth * progress
                val strokeWidth = 1.6.dp.toPx()
                for (line in 0 until layout.lineCount) {
                    if (remaining <= 0f) break
                    val left = layout.getLineLeft(line)
                    val right = layout.getLineRight(line)
                    val lineWidth = (right - left).coerceAtLeast(0f)
                    val drawWidth = remaining.coerceAtMost(lineWidth)
                    val y = (layout.getLineTop(line) + layout.getLineBottom(line)) / 2f
                    drawLine(
                        color = color,
                        start = Offset(left, y),
                        end = Offset(left + drawWidth, y),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                    remaining -= lineWidth
                }
            }
        }
    )
}

@Composable
private fun WorkLogTaskCard(
    task: TodayTaskItem,
    goalHours: Float,
    animationsEnabled: Boolean,
    onOpenDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val itemIcon = task.routine.displayIcon()
    val itemColor = task.routine.displayThemedColor()
    val logged = task.workHours
    val progress = if (goalHours > 0f) (logged / goalHours).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(if (animationsEnabled) 450 else 0),
        label = "work_progress"
    )
    val displayProgress = if (animationsEnabled) animatedProgress else progress

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenDialog),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(itemColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = itemIcon,
                        contentDescription = task.routine.category.displayName,
                        tint = itemColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = task.routine.formattedTime(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = task.routine.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                FilledTonalButton(
                    onClick = onOpenDialog,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(if (logged > 0f) "Düzenle" else "Saat gir")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (logged > 0f) {
                            "${DateUtils.formatHoursTr(logged)} / ${DateUtils.formatHoursTr(goalHours)} sa"
                        } else {
                            "0 / ${DateUtils.formatHoursTr(goalHours)} sa"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = itemColor
                    )
                    Text(
                        text = "%${(progress * 100).toInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LinearProgressIndicator(
                    progress = { displayProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = itemColor,
                    trackColor = itemColor.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}
