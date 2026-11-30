package com.gunlukgelisim.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gunlukgelisim.app.data.BadgeDefinition
import com.gunlukgelisim.app.data.DailyLog
import com.gunlukgelisim.app.data.DailyMood
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.data.FutureNote
import com.gunlukgelisim.app.data.FutureNoteSelector
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class WeekDayItem(
    val date: LocalDate,
    val shortDayName: String,
    val dayOfMonth: Int,
    val completionRatio: Float,
    val hasScheduledTasks: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean
)

data class TodayTaskItem(
    val routine: RoutineItem,
    val log: DailyLog?,
    val isNextUp: Boolean
) {
    val isCompleted: Boolean get() = log?.completed == true
    val workHours: Float get() = log?.workHours ?: 0f
}

data class TodayUiState(
    val isLoading: Boolean = true,
    val todayDate: LocalDate = DateUtils.today(),
    val date: LocalDate = DateUtils.today(),
    val dateLabel: String = DateUtils.formatTurkishFullDate(DateUtils.today()),
    val greeting: String = DateUtils.greetingForTime(),
    val weekDays: List<WeekDayItem> = emptyList(),
    val tasks: List<TodayTaskItem> = emptyList(),
    val nextUpTask: TodayTaskItem? = null,
    val nextUpRelativeTime: String? = null,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val currentStreak: Int = 0,
    val dailyWorkGoalHours: Float = 8f,
    val isMutedToday: Boolean = false,
    val hasAnyEnabledRoutines: Boolean = true,
    val dailyMood: DailyMood? = null,
    val showMoodCard: Boolean = false,
    val celebrationBadge: BadgeDefinition? = null,
    val celebratedDate: String? = null,
    val showNotesOnToday: Boolean = true,
    val dueFutureNotes: List<FutureNote> = emptyList(),
    val rotationFutureNotes: List<FutureNote> = emptyList()
) {
    val isToday: Boolean get() = date == todayDate
}

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val repository: RoutineRepository
) : ViewModel() {

    private val todayDateFlow = MutableStateFlow(DateUtils.today())
    private val selectedDateFlow = MutableStateFlow(DateUtils.today())
    private val timeRefreshTick = MutableStateFlow(0)
    private val sessionDeliveredNoteIds = MutableStateFlow<Pair<LocalDate, Set<Int>>>(
        DateUtils.today() to emptySet()
    )

    val uiState: StateFlow<TodayUiState> = combine(
        todayDateFlow,
        selectedDateFlow,
        timeRefreshTick
    ) { today, selected, _ -> today to selected }
        .flatMapLatest { (today, rawSelected) ->
            val earliest = today.minusDays(6)
            val selectedDate = when {
                rawSelected.isAfter(today) -> today
                rawSelected.isBefore(earliest) -> earliest
                else -> rawSelected
            }
            val selectedDateStr = selectedDate.toStorageString()
            val todayStr = today.toStorageString()

            val notesAndSettingsFlow = combine(
                repository.observeFutureNotes(),
                sessionDeliveredNoteIds,
                repository.settingsFlow
            ) { notes, sessionDelivered, settings ->
                Triple(notes, sessionDelivered, settings)
            }

            combine(
                repository.observeRoutines(),
                repository.observeLogsByDate(selectedDateStr),
                repository.observeAllLogs(),
                repository.observeMoodByDate(selectedDateStr),
                notesAndSettingsFlow
            ) { routines, selectedLogs, allLogs, dailyMood, (allNotes, sessionDelivered, settings) ->
                val enabledRoutines = routines.filter { it.enabled }
                val scheduledForDay = enabledRoutines
                    .filter { it.isScheduledOn(selectedDate.dayOfWeek) }
                    .sortedWith(compareBy<RoutineItem> { it.hour }.thenBy { it.minute }.thenBy { it.id })

                val logByItemId = selectedLogs.associateBy { it.itemId }
                val isToday = selectedDate == today
                val nowTime = LocalTime.now()
                val nowMinutes = nowTime.hour * 60 + nowTime.minute

                val completedIdsToday = selectedLogs.filter { it.completed }.map { it.itemId }.toSet()
                val nextUpRoutine = if (isToday) {
                    DateUtils.findNextPendingRoutine(
                        scheduledRoutines = scheduledForDay,
                        completedIds = completedIdsToday,
                        nowTime = nowTime
                    )
                } else {
                    null
                }
                val nextUpId = nextUpRoutine?.id

                val taskItems = scheduledForDay.map { routine ->
                    TodayTaskItem(
                        routine = routine,
                        log = logByItemId[routine.id],
                        isNextUp = routine.id == nextUpId
                    )
                }

                val nextUpTask = taskItems.firstOrNull { it.isNextUp }
                val nextUpRelativeTime = nextUpRoutine?.let {
                    DateUtils.formatRelativeTimeTr(it.timeInMinutes() - nowMinutes)
                }

                val completedByDate = allLogs
                    .filter { it.completed }
                    .groupBy { it.date }
                    .mapValues { (_, list) -> list.map { it.itemId }.toSet() }

                val weekDays = (-6L..0L).map { offset ->
                    val dayDate = today.plusDays(offset)
                    val scheduledCount = enabledRoutines.count { it.isScheduledOn(dayDate.dayOfWeek) }
                    val doneIds = completedByDate[dayDate.toStorageString()].orEmpty()
                    val doneCount = enabledRoutines.count {
                        it.isScheduledOn(dayDate.dayOfWeek) && it.id in doneIds
                    }
                    val ratio = if (scheduledCount > 0) {
                        (doneCount.toFloat() / scheduledCount.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    WeekDayItem(
                        date = dayDate,
                        shortDayName = DateUtils.turkishShortDayName(dayDate.dayOfWeek),
                        dayOfMonth = dayDate.dayOfMonth,
                        completionRatio = ratio,
                        hasScheduledTasks = scheduledCount > 0,
                        isToday = dayDate == today,
                        isSelected = dayDate == selectedDate
                    )
                }

                val completedCount = taskItems.count { it.isCompleted }
                val (currentStreak, _) = DateUtils.calculateStreaks(routines, allLogs, today)

                val baseGreeting = DateUtils.greetingForTime(nowTime)
                val trimmedName = settings.userName.trim()
                val heading = when {
                    isToday && trimmedName.isNotEmpty() -> "$baseGreeting, $trimmedName"
                    isToday -> baseGreeting
                    selectedDate == today.minusDays(1) -> "Dün"
                    else -> DateUtils.turkishDayName(selectedDate.dayOfWeek)
                }

                val celebrationBadge = settings.pendingBadgeCelebrations
                    .mapNotNull { BadgeDefinition.fromId(it) }
                    .firstOrNull()

                val allTasksCompleted = taskItems.isNotEmpty() && completedCount >= taskItems.size
                val showMoodCard = !isToday ||
                    nowTime.hour >= 18 ||
                    allTasksCompleted ||
                    dailyMood != null

                val activeSessionDelivered = if (sessionDelivered.first == today) {
                    sessionDelivered.second
                } else {
                    emptySet()
                }
                val dueFutureNotes = FutureNoteSelector.dueForToday(
                    notes = allNotes,
                    todayStr = todayStr,
                    sessionDeliveredIds = activeSessionDelivered
                )
                val rotationFutureNotes = FutureNoteSelector.rotationNotes(allNotes)

                TodayUiState(
                    isLoading = false,
                    todayDate = today,
                    date = selectedDate,
                    dateLabel = DateUtils.formatTurkishFullDate(selectedDate),
                    greeting = heading,
                    weekDays = weekDays,
                    tasks = taskItems,
                    nextUpTask = nextUpTask,
                    nextUpRelativeTime = nextUpRelativeTime,
                    completedCount = completedCount,
                    totalCount = taskItems.size,
                    currentStreak = currentStreak,
                    dailyWorkGoalHours = settings.dailyWorkGoalHours,
                    isMutedToday = settings.isMutedOn(todayStr),
                    hasAnyEnabledRoutines = enabledRoutines.isNotEmpty(),
                    dailyMood = dailyMood,
                    showMoodCard = showMoodCard,
                    celebrationBadge = celebrationBadge,
                    celebratedDate = settings.celebratedDate,
                    showNotesOnToday = settings.showNotesOnToday,
                    dueFutureNotes = dueFutureNotes,
                    rotationFutureNotes = rotationFutureNotes
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TodayUiState()
        )

    init {
        // Ekran açık kalırsa göreli saatler ve gece yarısı gün geçişi güncel kalsın
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                refreshClock()
            }
        }
    }

    fun refreshClock() {
        val newToday = DateUtils.today()
        val oldToday = todayDateFlow.value
        if (oldToday != newToday) {
            todayDateFlow.value = newToday
            val currentSelected = selectedDateFlow.value
            if (currentSelected == oldToday ||
                currentSelected.isAfter(newToday) ||
                currentSelected.isBefore(newToday.minusDays(6))
            ) {
                selectedDateFlow.value = newToday
            }
        }
        timeRefreshTick.value++
    }

    fun selectDate(date: LocalDate) {
        val today = todayDateFlow.value
        val earliest = today.minusDays(6)
        if (!date.isAfter(today) && !date.isBefore(earliest)) {
            selectedDateFlow.value = date
        }
    }

    fun returnToToday() {
        selectedDateFlow.value = todayDateFlow.value
    }

    fun toggleMuteToday() {
        viewModelScope.launch {
            val todayStr = todayDateFlow.value.toStorageString()
            val currentlyMuted = uiState.value.isMutedToday
            repository.setMutedForToday(muted = !currentlyMuted, todayStr = todayStr)
        }
    }

    private val pendingToggleJobs = mutableMapOf<Pair<String, Int>, Job>()

    fun toggleTask(itemId: Int, completed: Boolean, date: LocalDate = selectedDateFlow.value) {
        scheduleToggleTask(date = date, itemId = itemId, completed = completed, delayMs = 0L)
    }

    fun scheduleToggleTask(
        date: LocalDate,
        itemId: Int,
        completed: Boolean,
        delayMs: Long
    ) {
        val dateStr = date.toStorageString()
        val key = dateStr to itemId
        pendingToggleJobs.remove(key)?.cancel()
        val job = viewModelScope.launch {
            if (delayMs > 0L) {
                delay(delayMs)
            }
            repository.toggleCompletion(dateStr, itemId, completed)
        }
        pendingToggleJobs[key] = job
        job.invokeOnCompletion {
            if (pendingToggleJobs[key] === job) {
                pendingToggleJobs.remove(key)
            }
        }
    }

    fun cancelPendingToggle(date: LocalDate, itemId: Int) {
        val key = date.toStorageString() to itemId
        pendingToggleJobs.remove(key)?.cancel()
    }

    fun logWorkHours(itemId: Int, hours: Float) {
        viewModelScope.launch {
            val dateStr = selectedDateFlow.value.toStorageString()
            repository.logWorkHours(dateStr, itemId, hours)
        }
    }

    fun saveDailyMood(mood: Int, energy: Int, note: String?) {
        viewModelScope.launch {
            val dateStr = selectedDateFlow.value.toStorageString()
            repository.saveDailyMood(
                date = dateStr,
                mood = mood,
                energy = energy,
                note = note
            )
        }
    }

    fun dismissBadgeCelebration(badgeId: String) {
        viewModelScope.launch {
            repository.dismissBadgeCelebration(badgeId)
        }
    }

    fun markDayCelebrated(dateStr: String) {
        viewModelScope.launch {
            repository.markDayCelebrated(dateStr)
        }
    }

    fun saveFutureNote(note: FutureNote) {
        viewModelScope.launch {
            repository.saveFutureNote(note)
        }
    }

    fun deleteFutureNote(note: FutureNote) {
        viewModelScope.launch {
            repository.deleteFutureNote(note)
        }
    }

    fun restoreFutureNote(note: FutureNote) {
        viewModelScope.launch {
            repository.restoreFutureNote(note)
        }
    }

    fun markFutureNoteDelivered(noteId: Int) {
        val today = todayDateFlow.value
        val current = sessionDeliveredNoteIds.value
        val updatedSet = if (current.first == today) {
            current.second + noteId
        } else {
            setOf(noteId)
        }
        sessionDeliveredNoteIds.value = today to updatedSet
        viewModelScope.launch {
            repository.markFutureNoteDelivered(noteId)
        }
    }

    fun toggleFutureNoteFavorite(note: FutureNote) {
        viewModelScope.launch {
            repository.setFutureNoteFavorite(note.id, !note.favorite)
        }
    }

    companion object {
        fun factory(repository: RoutineRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TodayViewModel(repository) as T
                }
            }
    }
}
