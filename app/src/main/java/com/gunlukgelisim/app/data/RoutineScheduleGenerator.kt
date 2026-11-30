package com.gunlukgelisim.app.data

import java.util.Locale
import kotlin.math.roundToInt

data class UserScheduleProfile(
    val userName: String = "",
    val wakeTime: String = DEFAULT_WAKE_TIME,
    val sleepTime: String = DEFAULT_SLEEP_TIME,
    val works: Boolean = true,
    val workStart: String = DEFAULT_WORK_START,
    val workEnd: String = DEFAULT_WORK_END
) {
    companion object {
        const val DEFAULT_WAKE_TIME = "07:30"
        const val DEFAULT_SLEEP_TIME = "23:30"
        const val DEFAULT_WORK_START = "09:00"
        const val DEFAULT_WORK_END = "18:00"
    }
}

object RoutineScheduleGenerator {

    private const val MINUTES_PER_DAY = 24 * 60

    fun parseTime(hhMm: String, fallbackHour: Int, fallbackMinute: Int): Pair<Int, Int> {
        val parts = hhMm.trim().split(":")
        if (parts.size != 2) return fallbackHour to fallbackMinute
        val h = parts[0].toIntOrNull()
        val m = parts[1].toIntOrNull()
        if (h == null || m == null || h !in 0..23 || m !in 0..59) {
            return fallbackHour to fallbackMinute
        }
        return h to m
    }

    fun parseTimeMinutes(hhMm: String, fallbackMinutes: Int): Int {
        val (h, m) = parseTime(hhMm, fallbackMinutes / 60, fallbackMinutes % 60)
        return h * 60 + m
    }

    fun formatTime(hour: Int, minute: Int): String =
        String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    fun roundTo5Minutes(totalMinutes: Int): Pair<Int, Int> {
        val rounded = (totalMinutes / 5.0).roundToInt() * 5
        val normalized = ((rounded % MINUTES_PER_DAY) + MINUTES_PER_DAY) % MINUTES_PER_DAY
        return (normalized / 60) to (normalized % 60)
    }

    fun buildRoutines(profile: UserScheduleProfile): List<RoutineItem> {
        val wake = parseTimeMinutes(profile.wakeTime, 7 * 60 + 30)
        val rawSleep = parseTimeMinutes(profile.sleepTime, 23 * 60 + 30)
        val effectiveSleep = if (rawSleep <= wake) rawSleep + MINUTES_PER_DAY else rawSleep

        val workStart = parseTimeMinutes(profile.workStart, 9 * 60)
        val rawWorkEnd = parseTimeMinutes(profile.workEnd, 18 * 60)
        val effectiveWorkEnd = if (rawWorkEnd <= workStart) rawWorkEnd + MINUTES_PER_DAY else rawWorkEnd
        val baseWorkEnd = if (profile.works) effectiveWorkEnd else 18 * 60

        val breakfast = roundTo5Minutes(wake + 30)
        val movement = roundTo5Minutes(wake + 180)
        val lunchRaw = if (profile.works) {
            val mid = (workStart + effectiveWorkEnd) / 2.0
            ((mid / 30.0).roundToInt() * 30).coerceIn(12 * 60, 13 * 60 + 30)
        } else {
            13 * 60
        }
        val lunch = roundTo5Minutes(lunchRaw)
        val special = roundTo5Minutes(if (profile.works) effectiveWorkEnd - 120 else 16 * 60)
        val sport = roundTo5Minutes(if (profile.works) effectiveWorkEnd + 30 else 18 * 60)
        val dinner = roundTo5Minutes(minOf(baseWorkEnd + 90, effectiveSleep - 180))
        val workStartRounded = roundTo5Minutes(workStart)
        val workLog = roundTo5Minutes(minOf(baseWorkEnd + 150, effectiveSleep - 90))
        val personalGrowth = roundTo5Minutes(effectiveSleep - 150)
        val selfCare = roundTo5Minutes(effectiveSleep - 60)

        return listOf(
            RoutineItem(
                title = "Kahvaltı",
                category = Category.BESLENME,
                hour = breakfast.first,
                minute = breakfast.second,
                enabled = true
            ),
            RoutineItem(
                title = "İş başlangıcı",
                category = Category.IS,
                hour = workStartRounded.first,
                minute = workStartRounded.second,
                enabled = profile.works
            ),
            RoutineItem(
                title = "Rutin hareket (esneme / kısa yürüyüş)",
                category = Category.HAREKET,
                hour = movement.first,
                minute = movement.second,
                enabled = true
            ),
            RoutineItem(
                title = "Öğle yemeği",
                category = Category.BESLENME,
                hour = lunch.first,
                minute = lunch.second,
                enabled = true
            ),
            RoutineItem(
                title = "Özel aktivite",
                category = Category.OZEL,
                hour = special.first,
                minute = special.second,
                enabled = true
            ),
            RoutineItem(
                title = "Spor",
                category = Category.SPOR,
                hour = sport.first,
                minute = sport.second,
                enabled = true
            ),
            RoutineItem(
                title = "Akşam yemeği",
                category = Category.BESLENME,
                hour = dinner.first,
                minute = dinner.second,
                enabled = true
            ),
            RoutineItem(
                title = "Bugün kaç saat çalıştın?",
                category = Category.IS,
                hour = workLog.first,
                minute = workLog.second,
                enabled = profile.works,
                type = RoutineType.WORK_LOG
            ),
            RoutineItem(
                title = "Kişisel gelişim (okuma / öğrenme)",
                category = Category.GELISIM,
                hour = personalGrowth.first,
                minute = personalGrowth.second,
                enabled = true
            ),
            RoutineItem(
                title = "Kişisel bakım",
                category = Category.BAKIM,
                hour = selfCare.first,
                minute = selfCare.second,
                enabled = true
            )
        ).sortedWith(compareBy<RoutineItem> { it.hour }.thenBy { it.minute })
    }

    /**
     * Var olan bir görevi yeniden oluşturulan şablon göreviyle eşleştirir.
     * Bu sayede primary key (id) korunarak UPDATE yapılır ve geçmiş DailyLog kayıtları silinmez.
     */
    fun findMatchingExisting(
        generated: RoutineItem,
        existing: List<RoutineItem>,
        alreadyMatchedIds: Set<Int>
    ): RoutineItem? {
        val candidates = existing.filter {
            it.id !in alreadyMatchedIds && it.category != Category.KENDI
        }
        if (generated.type == RoutineType.WORK_LOG) {
            candidates.firstOrNull { it.type == RoutineType.WORK_LOG }?.let { return it }
        }
        val normalizedTarget = generated.title.trim().lowercase(Locale.forLanguageTag("tr-TR"))
        candidates.firstOrNull {
            it.title.trim().lowercase(Locale.forLanguageTag("tr-TR")) == normalizedTarget
        }?.let { return it }

        // Başlık hafifçe düzenlendiyse başlangıç ön ekine ve kategoriye göre eşleştir
        val prefix = normalizedTarget.substringBefore(" (")
        return candidates.firstOrNull {
            it.category == generated.category &&
                it.type == generated.type &&
                it.title.trim().lowercase(Locale.forLanguageTag("tr-TR")).startsWith(prefix)
        }
    }
}
