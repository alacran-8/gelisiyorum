package com.gunlukgelisim.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gunlukgelisim.app.data.BadgeEvaluator
import com.gunlukgelisim.app.data.BadgeProgressItem
import com.gunlukgelisim.app.data.Category
import com.gunlukgelisim.app.data.DailyMood
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.data.RoutineRepository
import com.gunlukgelisim.app.data.WeeklyReportCalculator
import com.gunlukgelisim.app.data.WeeklySummaryData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

data class DayCompletionStat(
    val dayLabel: String,
    val percentage: Int,
    val completedCount: Int,
    val totalCount: Int,
    val isToday: Boolean
)

data class DayWorkStat(
    val dayLabel: String,
    val hours: Float,
    val isToday: Boolean
)

data class CategoryStat(
    val category: Category,
    val completed: Int,
    val scheduled: Int,
    val percentage: Int
)

data class MoodCompletionPoint(
    val date: LocalDate,
    val label: String,
    val completionPct: Int,
    val mood: Int?,
    val isToday: Boolean
)

data class HeatmapDayItem(
    val date: LocalDate,
    val dayOfMonth: Int,
    val completedCount: Int,
    val totalCount: Int,
    val completionRatio: Float,
    val level: Int,
    val workHours: Float,
    val mood: DailyMood?,
    val isToday: Boolean,
    val isFuture: Boolean,
    val isWithinEditableWindow: Boolean
)

data class MonthlyHeatmapState(
    val yearMonth: YearMonth,
    val monthTitle: String,
    val canGoNext: Boolean,
    val leadingEmptyDays: Int,
    val days: List<HeatmapDayItem>
)

data class StatsUiState(
    val isLoading: Boolean = true,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val weeklyCompletionAvg: Int = 0,
    val dailyCompletion: List<DayCompletionStat> = emptyList(),
    val dailyWorkHours: List<DayWorkStat> = emptyList(),
    val averageWorkHours: Float = 0f,
    val workGoalHours: Float = 8f,
    val categoryStats: List<CategoryStat> = emptyList(),
    val hasAnyRoutines: Boolean = false,
    val weeklySummary: WeeklySummaryData? = null,
    val heatmap: MonthlyHeatmapState? = null,
    val moodCompletion14Days: List<MoodCompletionPoint> = emptyList(),
    val badges: List<BadgeProgressItem> = emptyList()
)

class StatsViewModel(
    repository: RoutineRepository
) : ViewModel() {

    private val todayDateFlow = MutableStateFlow(DateUtils.today())
    private val selectedMonthFlow = MutableStateFlow(YearMonth.from(DateUtils.today()))
    private val timeRefreshTick = MutableStateFlow(0)

    private val dateAndMonthFlow = combine(
        todayDateFlow,
        selectedMonthFlow,
        timeRefreshTick
    ) { today, selectedMonth, _ -> today to selectedMonth }

    val uiState: StateFlow<StatsUiState> = combine(
        repository.observeRoutines(),
        repository.observeAllLogs(),
        repository.observeAllMoods(),
        repository.settingsFlow,
        dateAndMonthFlow
    ) { routines, allLogs, allMoods, settings, (today, selectedMonth) ->
        val currentMonth = YearMonth.from(today)
        val clampedMonth = if (selectedMonth.isAfter(currentMonth)) currentMonth else selectedMonth

        val enabledRoutines = routines.filter { it.enabled }
        val logsByDate = allLogs.groupBy { it.date }
        val moodsByDate = allMoods.associateBy { it.date }

        val last7Dates = (6L downTo 0L).map { today.minusDays(it) }

        val dailyCompletion = last7Dates.map { date ->
            val dateStr = date.toStorageString()
            val scheduled = enabledRoutines.filter { it.isScheduledOn(date.dayOfWeek) }
            val dayLogs = logsByDate[dateStr].orEmpty()
            val doneIds = dayLogs.filter { it.completed }.map { it.itemId }.toSet()
            val completedCount = scheduled.count { it.id in doneIds }
            val pct = if (scheduled.isEmpty()) 0 else ((completedCount * 100f) / scheduled.size).roundToInt()
            DayCompletionStat(
                dayLabel = DateUtils.turkishShortDayName(date.dayOfWeek),
                percentage = pct,
                completedCount = completedCount,
                totalCount = scheduled.size,
                isToday = date == today
            )
        }

        val dailyWork = last7Dates.map { date ->
            val dateStr = date.toStorageString()
            val hours = logsByDate[dateStr].orEmpty()
                .mapNotNull { it.workHours }
                .sum()
            DayWorkStat(
                dayLabel = DateUtils.turkishShortDayName(date.dayOfWeek),
                hours = hours,
                isToday = date == today
            )
        }

        val workedDays = dailyWork.filter { it.hours > 0f }
        val averageWorkHours = if (workedDays.isNotEmpty()) {
            dailyWork.sumOf { it.hours.toDouble() }.toFloat() / 7f
        } else {
            0f
        }

        val scheduledDays = dailyCompletion.filter { it.totalCount > 0 }
        val weeklyCompletionAvg = if (scheduledDays.isEmpty()) {
            0
        } else {
            scheduledDays.map { it.percentage }.average().roundToInt()
        }

        val categoryStats = Category.entries.mapNotNull { category ->
            val catRoutines = enabledRoutines.filter { it.category == category }
            if (catRoutines.isEmpty()) return@mapNotNull null

            var scheduledTotal = 0
            var completedTotal = 0
            last7Dates.forEach { date ->
                val dayScheduled = catRoutines.filter { it.isScheduledOn(date.dayOfWeek) }
                if (dayScheduled.isNotEmpty()) {
                    scheduledTotal += dayScheduled.size
                    val doneIds = logsByDate[date.toStorageString()].orEmpty()
                        .filter { it.completed }
                        .map { it.itemId }
                        .toSet()
                    completedTotal += dayScheduled.count { it.id in doneIds }
                }
            }
            val pct = if (scheduledTotal == 0) 0 else ((completedTotal * 100f) / scheduledTotal).roundToInt()
            CategoryStat(
                category = category,
                completed = completedTotal,
                scheduled = scheduledTotal,
                percentage = pct
            )
        }

        val (currentStreak, longestStreak) = DateUtils.calculateStreaks(routines, allLogs, today)
        val totalCompletedTasks = allLogs.count { it.completed }
        val badges = BadgeEvaluator.buildProgressList(
            currentStreak = currentStreak,
            totalCompletedTasks = totalCompletedTasks,
            earnedBadges = settings.earnedBadges
        )

        val weeklySummary = WeeklyReportCalculator.calculate(
            routines = routines,
            logs = allLogs,
            moods = allMoods,
            endDate = today
        )

        // Son 14 gün ruh hali + tamamlanma
        val last14Dates = (13L downTo 0L).map { today.minusDays(it) }
        val moodCompletion14Days = last14Dates.map { date ->
            val dateStr = date.toStorageString()
            val scheduled = enabledRoutines.filter { it.isScheduledOn(date.dayOfWeek) }
            val dayLogs = logsByDate[dateStr].orEmpty()
            val doneIds = dayLogs.filter { it.completed }.map { it.itemId }.toSet()
            val completedCount = scheduled.count { it.id in doneIds }
            val pct = if (scheduled.isEmpty()) 0 else ((completedCount * 100f) / scheduled.size).roundToInt()
            MoodCompletionPoint(
                date = date,
                label = date.dayOfMonth.toString(),
                completionPct = pct,
                mood = moodsByDate[dateStr]?.mood,
                isToday = date == today
            )
        }

        // Aylık ısı haritası
        val firstDayOfMonth = clampedMonth.atDay(1)
        val leadingEmptyDays = firstDayOfMonth.dayOfWeek.value - 1 // Pzt = 0 .. Paz = 6
        val editableStart = today.minusDays(6)
        val monthDays = (1..clampedMonth.lengthOfMonth()).map { dayNum ->
            val date = clampedMonth.atDay(dayNum)
            val dateStr = date.toStorageString()
            val isFuture = date.isAfter(today)
            val scheduled = enabledRoutines.filter { it.isScheduledOn(date.dayOfWeek) }
            val dayLogs = logsByDate[dateStr].orEmpty()
            val doneIds = dayLogs.filter { it.completed }.map { it.itemId }.toSet()
            val completedCount = if (isFuture) 0 else scheduled.count { it.id in doneIds }
            val totalCount = scheduled.size
            val ratio = if (!isFuture && totalCount > 0) {
                (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            val level = if (isFuture) 0 else heatmapLevelFor(ratio, completedCount)
            val workHours = if (isFuture) 0f else dayLogs.mapNotNull { it.workHours }.sum()

            HeatmapDayItem(
                date = date,
                dayOfMonth = dayNum,
                completedCount = completedCount,
                totalCount = totalCount,
                completionRatio = ratio,
                level = level,
                workHours = workHours,
                mood = if (isFuture) null else moodsByDate[dateStr],
                isToday = date == today,
                isFuture = isFuture,
                isWithinEditableWindow = !isFuture && !date.isBefore(editableStart)
            )
        }

        val heatmap = MonthlyHeatmapState(
            yearMonth = clampedMonth,
            monthTitle = DateUtils.formatTurkishMonthYear(clampedMonth),
            canGoNext = clampedMonth.isBefore(currentMonth),
            leadingEmptyDays = leadingEmptyDays,
            days = monthDays
        )

        StatsUiState(
            isLoading = false,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            weeklyCompletionAvg = weeklyCompletionAvg,
            dailyCompletion = dailyCompletion,
            dailyWorkHours = dailyWork,
            averageWorkHours = averageWorkHours,
            workGoalHours = settings.dailyWorkGoalHours,
            categoryStats = categoryStats,
            hasAnyRoutines = enabledRoutines.isNotEmpty(),
            weeklySummary = weeklySummary,
            heatmap = heatmap,
            moodCompletion14Days = moodCompletion14Days,
            badges = badges
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                refreshClock()
            }
        }
    }

    fun refreshClock() {
        val newToday = DateUtils.today()
        val oldToday = todayDateFlow.value
        if (oldToday != newToday) {
            val oldCurrentMonth = YearMonth.from(oldToday)
            val newCurrentMonth = YearMonth.from(newToday)
            todayDateFlow.value = newToday
            if (selectedMonthFlow.value == oldCurrentMonth ||
                selectedMonthFlow.value.isAfter(newCurrentMonth)
            ) {
                selectedMonthFlow.value = newCurrentMonth
            }
        }
        timeRefreshTick.value++
    }

    fun previousMonth() {
        selectedMonthFlow.value = selectedMonthFlow.value.minusMonths(1)
    }

    fun nextMonth() {
        val currentMonth = YearMonth.from(todayDateFlow.value)
        val next = selectedMonthFlow.value.plusMonths(1)
        if (!next.isAfter(currentMonth)) {
            selectedMonthFlow.value = next
        }
    }

    companion object {
        fun heatmapLevelFor(ratio: Float, completedCount: Int): Int = when {
            completedCount <= 0 || ratio <= 0f -> 0
            ratio < 0.30f -> 1
            ratio < 0.60f -> 2
            ratio < 0.85f -> 3
            else -> 4
        }

        fun factory(repository: RoutineRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StatsViewModel(repository) as T
                }
            }
    }
}
