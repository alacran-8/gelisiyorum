package com.gunlukgelisim.app.data

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object DateUtils {
    private val isoFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val trLocale: Locale = Locale.forLanguageTag("tr-TR")

    fun today(): LocalDate = LocalDate.now()

    fun todayString(): String = today().toStorageString()

    fun LocalDate.toStorageString(): String = format(isoFormatter)

    fun parseStorageDate(date: String): LocalDate = LocalDate.parse(date, isoFormatter)

    fun turkishMonthName(month: Month): String = when (month) {
        Month.JANUARY -> "Ocak"
        Month.FEBRUARY -> "Şubat"
        Month.MARCH -> "Mart"
        Month.APRIL -> "Nisan"
        Month.MAY -> "Mayıs"
        Month.JUNE -> "Haziran"
        Month.JULY -> "Temmuz"
        Month.AUGUST -> "Ağustos"
        Month.SEPTEMBER -> "Eylül"
        Month.OCTOBER -> "Ekim"
        Month.NOVEMBER -> "Kasım"
        Month.DECEMBER -> "Aralık"
    }

    fun turkishDayName(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "Pazartesi"
        DayOfWeek.TUESDAY -> "Salı"
        DayOfWeek.WEDNESDAY -> "Çarşamba"
        DayOfWeek.THURSDAY -> "Perşembe"
        DayOfWeek.FRIDAY -> "Cuma"
        DayOfWeek.SATURDAY -> "Cumartesi"
        DayOfWeek.SUNDAY -> "Pazar"
    }

    fun turkishShortDayName(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "Pzt"
        DayOfWeek.TUESDAY -> "Sal"
        DayOfWeek.WEDNESDAY -> "Çar"
        DayOfWeek.THURSDAY -> "Per"
        DayOfWeek.FRIDAY -> "Cum"
        DayOfWeek.SATURDAY -> "Cmt"
        DayOfWeek.SUNDAY -> "Paz"
    }

    fun formatTurkishFullDate(date: LocalDate): String =
        "${date.dayOfMonth} ${turkishMonthName(date.month)} ${turkishDayName(date.dayOfWeek)}"

    fun formatTurkishShortDate(date: LocalDate): String =
        "${date.dayOfMonth} ${turkishMonthName(date.month)} ${turkishShortDayName(date.dayOfWeek)}"

    fun formatTurkishMonthYear(yearMonth: YearMonth): String =
        "${turkishMonthName(yearMonth.month)} ${yearMonth.year}"

    fun formatTurkishDayMonthYear(date: LocalDate): String =
        "${date.dayOfMonth} ${turkishMonthName(date.month)} ${date.year}"

    fun turkishYearLocativeSuffix(year: Int): String {
        val lastDigit = abs(year) % 10
        if (lastDigit != 0) {
            return when (lastDigit) {
                3, 4, 5 -> "'te"
                6, 9 -> "'da"
                else -> "'de"
            }
        }
        return when (abs(year) % 100) {
            10, 30, 90 -> "'da"
            40, 60 -> "'ta"
            70 -> "'te"
            else -> "'de"
        }
    }

    fun formatTurkishDateWithLocative(date: LocalDate): String =
        "${formatTurkishDayMonthYear(date)}${turkishYearLocativeSuffix(date.year)}"

    fun epochMillisToLocalDate(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalDate = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()

    fun formatOneDecimalTr(value: Float): String =
        String.format(trLocale, "%.1f", value)

    fun findNextPendingRoutine(
        scheduledRoutines: List<RoutineItem>,
        completedIds: Set<Int>,
        nowTime: LocalTime = LocalTime.now()
    ): RoutineItem? {
        val uncompleted = scheduledRoutines.filter { it.id !in completedIds }
        if (uncompleted.isEmpty()) return null
        val nowMinutes = nowTime.hour * 60 + nowTime.minute
        return uncompleted.firstOrNull { it.timeInMinutes() >= nowMinutes - 30 }
            ?: uncompleted.firstOrNull()
    }

    fun formatDaysMaskSummary(daysMask: Int): String = when (daysMask) {
        RoutineItem.ALL_DAYS_MASK -> "Her gün"
        RoutineItem.WEEKDAYS_MASK -> "Hafta içi"
        RoutineItem.WEEKEND_MASK -> "Hafta sonu"
        0 -> "Gün seçilmedi"
        else -> DayOfWeek.entries
            .filter { (daysMask and RoutineItem.bitFor(it)) != 0 }
            .joinToString(", ") { turkishShortDayName(it) }
    }

    fun greetingForTime(time: LocalTime = LocalTime.now()): String = when (time.hour) {
        in 5..11 -> "Günaydın"
        in 12..17 -> "İyi günler"
        in 18..22 -> "İyi akşamlar"
        else -> "İyi geceler"
    }

    fun formatRelativeTimeTr(diffMinutes: Int): String {
        if (diffMinutes == 0) return "Şimdi"
        val suffix = if (diffMinutes > 0) "sonra" else "önce"
        val total = abs(diffMinutes)
        val hours = total / 60
        val mins = total % 60
        return when {
            hours == 0 -> "$mins dk $suffix"
            mins == 0 -> "$hours sa $suffix"
            else -> "$hours sa $mins dk $suffix"
        }
    }

    fun formatHoursTr(hours: Float): String {
        val rounded = (hours * 10f).roundToInt() / 10f
        return if (abs(rounded - rounded.roundToInt()) < 0.05f) {
            rounded.roundToInt().toString()
        } else {
            String.format(trLocale, "%.1f", rounded)
        }
    }

    fun parseHoursInput(raw: String): Float? {
        val cleaned = raw
            .trim()
            .lowercase(trLocale)
            .removeSuffix("saat")
            .removeSuffix("sa")
            .trim()
            .replace(',', '.')
        val value = cleaned.toFloatOrNull() ?: return null
        if (value.isNaN() || value.isInfinite() || value < 0f || value > 24f) return null
        return (value * 10f).roundToInt() / 10f
    }

    /**
     * En az %80 tamamlanan ardışık gün serisini hesaplar.
     * Bugün henüz %80'e ulaşmadıysa dün itibarıyla süren seriyi korur.
     */
    fun calculateStreaks(
        routines: List<RoutineItem>,
        logs: List<DailyLog>,
        today: LocalDate = today()
    ): Pair<Int, Int> {
        val enabledRoutines = routines.filter { it.enabled }
        if (enabledRoutines.isEmpty()) return 0 to 0

        val completedByDate = logs
            .filter { it.completed }
            .groupBy { it.date }
            .mapValues { (_, list) -> list.map { it.itemId }.toSet() }

        fun isDaySuccessful(date: LocalDate): Boolean {
            val scheduled = enabledRoutines.filter { it.isScheduledOn(date.dayOfWeek) }
            if (scheduled.isEmpty()) return false
            val doneIds = completedByDate[date.toStorageString()].orEmpty()
            val completedCount = scheduled.count { it.id in doneIds }
            return completedCount.toFloat() / scheduled.size.toFloat() >= 0.8f
        }

        // Mevcut seri
        var currentStreak = 0
        var cursor = if (isDaySuccessful(today)) today else today.minusDays(1)
        var safety = 0
        while (safety < 3660) {
            val scheduled = enabledRoutines.filter { it.isScheduledOn(cursor.dayOfWeek) }
            if (scheduled.isEmpty()) {
                cursor = cursor.minusDays(1)
                safety++
                continue
            }
            if (isDaySuccessful(cursor)) {
                currentStreak++
                cursor = cursor.minusDays(1)
            } else {
                break
            }
            safety++
        }

        // En uzun seri (kayıtlı ilk tarihten bugüne)
        val earliestDate = logs
            .mapNotNull { runCatching { parseStorageDate(it.date) }.getOrNull() }
            .minOrNull()
            ?: return currentStreak to currentStreak

        var longestStreak = currentStreak
        var running = 0
        var scanDate = earliestDate
        while (!scanDate.isAfter(today)) {
            val scheduled = enabledRoutines.filter { it.isScheduledOn(scanDate.dayOfWeek) }
            if (scheduled.isNotEmpty()) {
                if (isDaySuccessful(scanDate)) {
                    running++
                    if (running > longestStreak) longestStreak = running
                } else {
                    running = 0
                }
            }
            scanDate = scanDate.plusDays(1)
        }

        return currentStreak to longestStreak
    }
}
