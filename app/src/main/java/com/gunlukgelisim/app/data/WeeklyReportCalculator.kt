package com.gunlukgelisim.app.data

import com.gunlukgelisim.app.data.DateUtils.toStorageString
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt

data class CategoryPerformance(
    val category: Category,
    val completed: Int,
    val scheduled: Int,
    val percentage: Int
)

data class WeeklySummaryData(
    val completionPct: Int,
    val previousWeekCompletionPct: Int?,
    val deltaPercentagePoints: Int?,
    val bestCategory: CategoryPerformance?,
    val weakestCategory: CategoryPerformance?,
    val averageWorkHours: Float,
    val averageMood: Float?,
    val hasScheduledTasks: Boolean
)

object WeeklyReportCalculator {

    fun calculate(
        routines: List<RoutineItem>,
        logs: List<DailyLog>,
        moods: List<DailyMood>,
        endDate: LocalDate = DateUtils.today(),
        cutoffTime: LocalTime? = if (endDate == DateUtils.today()) LocalTime.now() else null
    ): WeeklySummaryData {
        val enabledRoutines = routines.filter { it.enabled }
        val logsByDate = logs.groupBy { it.date }
        val moodsByDate = moods.associateBy { it.date }
        val cutoffMinutes = cutoffTime?.let { it.hour * 60 + it.minute }

        val currentDates = (6L downTo 0L).map { endDate.minusDays(it) }
        val previousDates = (13L downTo 7L).map { endDate.minusDays(it) }

        val currentRatio = computeOverallCompletion(
            enabledRoutines = enabledRoutines,
            logsByDate = logsByDate,
            dates = currentDates,
            endDate = endDate,
            cutoffMinutes = cutoffMinutes
        )
        val hasPreviousLogs = previousDates.any { date ->
            logsByDate[date.toStorageString()].orEmpty().isNotEmpty()
        }
        val previousRatio = if (hasPreviousLogs) {
            computeOverallCompletion(
                enabledRoutines = enabledRoutines,
                logsByDate = logsByDate,
                dates = previousDates,
                endDate = endDate,
                cutoffMinutes = null
            )
        } else {
            null
        }

        val currentPct = currentRatio?.second ?: 0
        val previousPct = previousRatio?.second
        val delta = if (currentRatio != null && previousPct != null) {
            currentPct - previousPct
        } else {
            null
        }

        val categoryPerformances = Category.entries.mapNotNull { category ->
            val catRoutines = enabledRoutines.filter { it.category == category }
            if (catRoutines.isEmpty()) return@mapNotNull null

            var scheduledTotal = 0
            var completedTotal = 0
            currentDates.forEach { date ->
                val dayScheduled = catRoutines.filter {
                    it.isDueForReport(date, endDate, cutoffMinutes)
                }
                if (dayScheduled.isNotEmpty()) {
                    scheduledTotal += dayScheduled.size
                    val doneIds = logsByDate[date.toStorageString()].orEmpty()
                        .filter { it.completed }
                        .map { it.itemId }
                        .toSet()
                    completedTotal += dayScheduled.count { it.id in doneIds }
                }
            }
            if (scheduledTotal == 0) return@mapNotNull null
            val pct = ((completedTotal * 100f) / scheduledTotal).roundToInt()
            CategoryPerformance(
                category = category,
                completed = completedTotal,
                scheduled = scheduledTotal,
                percentage = pct
            )
        }

        val bestCategory = categoryPerformances.maxWithOrNull(
            compareBy<CategoryPerformance> { it.percentage }.thenBy { it.completed }
        )
        val weakestCategory = if (categoryPerformances.size >= 2) {
            categoryPerformances
                .filter { it.category != bestCategory?.category }
                .minWithOrNull(compareBy<CategoryPerformance> { it.percentage }.thenByDescending { it.scheduled })
        } else {
            null
        }

        val totalWorkHours = currentDates.sumOf { date ->
            logsByDate[date.toStorageString()].orEmpty()
                .mapNotNull { it.workHours }
                .sum()
                .toDouble()
        }.toFloat()
        val averageWorkHours = if (totalWorkHours > 0f) totalWorkHours / 7f else 0f

        val weekMoods = currentDates.mapNotNull { date ->
            moodsByDate[date.toStorageString()]?.mood
        }
        val averageMood = if (weekMoods.isNotEmpty()) {
            weekMoods.average().toFloat()
        } else {
            null
        }

        return WeeklySummaryData(
            completionPct = currentPct,
            previousWeekCompletionPct = previousPct,
            deltaPercentagePoints = delta,
            bestCategory = bestCategory,
            weakestCategory = weakestCategory,
            averageWorkHours = averageWorkHours,
            averageMood = averageMood,
            hasScheduledTasks = (currentRatio?.first ?: 0) > 0
        )
    }

    private fun computeOverallCompletion(
        enabledRoutines: List<RoutineItem>,
        logsByDate: Map<String, List<DailyLog>>,
        dates: List<LocalDate>,
        endDate: LocalDate,
        cutoffMinutes: Int?
    ): Pair<Int, Int>? {
        var totalScheduled = 0
        var totalCompleted = 0
        dates.forEach { date ->
            val scheduled = enabledRoutines.filter {
                it.isDueForReport(date, endDate, cutoffMinutes)
            }
            if (scheduled.isNotEmpty()) {
                totalScheduled += scheduled.size
                val doneIds = logsByDate[date.toStorageString()].orEmpty()
                    .filter { it.completed }
                    .map { it.itemId }
                    .toSet()
                totalCompleted += scheduled.count { it.id in doneIds }
            }
        }
        if (totalScheduled == 0) return null
        val pct = ((totalCompleted * 100f) / totalScheduled).roundToInt()
        return totalScheduled to pct
    }

    private fun RoutineItem.isDueForReport(
        date: LocalDate,
        endDate: LocalDate,
        cutoffMinutes: Int?
    ): Boolean {
        if (!isScheduledOn(date.dayOfWeek)) return false
        if (cutoffMinutes != null && date == endDate && timeInMinutes() > cutoffMinutes) {
            return false
        }
        return true
    }
}
