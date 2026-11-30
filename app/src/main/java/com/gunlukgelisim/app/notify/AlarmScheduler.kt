package com.gunlukgelisim.app.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineScheduleGenerator
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class AlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleRoutineAlarm(
        item: RoutineItem,
        afterMillis: Long = System.currentTimeMillis()
    ) {
        if (!item.enabled || item.daysMask == 0) {
            cancelRoutineAlarm(item.id)
            return
        }

        val triggerAtMillis = computeNextRoutineTriggerMillis(
            hour = item.hour,
            minute = item.minute,
            daysMask = item.daysMask,
            afterMillis = afterMillis
        ) ?: return

        val pendingIntent = buildRoutinePendingIntent(item.id)
        scheduleSafe(triggerAtMillis, pendingIntent)
    }

    fun cancelRoutineAlarm(itemId: Int) {
        alarmManager.cancel(buildRoutinePendingIntent(itemId))
        alarmManager.cancel(buildSnoozePendingIntent(itemId))
        alarmManager.cancel(buildFollowUpPendingIntent(itemId, date = null))
    }

    fun cancelSnoozeAlarm(itemId: Int) {
        alarmManager.cancel(buildSnoozePendingIntent(itemId))
    }

    fun scheduleSnoozeAlarm(itemId: Int, delayMinutes: Long = 15L) {
        val triggerAtMillis = System.currentTimeMillis() + delayMinutes * 60_000L
        val pendingIntent = buildSnoozePendingIntent(itemId)
        scheduleSafe(triggerAtMillis, pendingIntent)
    }

    fun scheduleFollowUpAlarm(itemId: Int, delayMinutes: Long, date: String) {
        val triggerAtMillis = System.currentTimeMillis() + delayMinutes * 60_000L
        val pendingIntent = buildFollowUpPendingIntent(itemId, date)
        scheduleSafe(triggerAtMillis, pendingIntent)
    }

    fun cancelFollowUpAlarm(itemId: Int) {
        alarmManager.cancel(buildFollowUpPendingIntent(itemId, date = null))
    }

    fun scheduleEndOfDaySummary(afterMillis: Long = System.currentTimeMillis()) {
        val triggerAtMillis = computeNextDailyTimeMillis(
            hour = SUMMARY_HOUR,
            minute = SUMMARY_MINUTE,
            afterMillis = afterMillis
        )
        val pendingIntent = buildSummaryPendingIntent()
        scheduleSafe(triggerAtMillis, pendingIntent)
    }

    fun cancelEndOfDaySummary() {
        alarmManager.cancel(buildSummaryPendingIntent())
    }

    fun scheduleWeeklyReport(afterMillis: Long = System.currentTimeMillis()) {
        val triggerAtMillis = computeNextWeeklyTimeMillis(
            dayOfWeek = WEEKLY_REPORT_DAY,
            hour = WEEKLY_REPORT_HOUR,
            minute = WEEKLY_REPORT_MINUTE,
            afterMillis = afterMillis
        )
        val pendingIntent = buildWeeklyReportPendingIntent()
        scheduleSafe(triggerAtMillis, pendingIntent)
    }

    fun cancelWeeklyReport() {
        alarmManager.cancel(buildWeeklyReportPendingIntent())
    }

    fun scheduleMorningNote(
        wakeTime: String?,
        afterMillis: Long = System.currentTimeMillis()
    ) {
        val (hour, minute) = computeMorningNoteTime(wakeTime)
        val triggerAtMillis = computeNextDailyTimeMillis(
            hour = hour,
            minute = minute,
            afterMillis = afterMillis
        )
        scheduleSafe(triggerAtMillis, buildMorningNotePendingIntent())
    }

    fun cancelMorningNote() {
        alarmManager.cancel(buildMorningNotePendingIntent())
    }

    // Gün değişince widget ve ekranlar yeni günü göstersin diye
    fun scheduleMidnightRefresh(afterMillis: Long = System.currentTimeMillis()) {
        val triggerAtMillis = computeNextDailyTimeMillis(
            hour = 0,
            minute = 1,
            afterMillis = afterMillis
        )
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            buildMidnightPendingIntent()
        )
    }

    private fun buildMidnightPendingIntent(): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = NotificationHelper.ACTION_MIDNIGHT_REFRESH
        }
        return PendingIntent.getBroadcast(
            context,
            NotificationHelper.MIDNIGHT_REFRESH_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun scheduleSafe(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        if (canScheduleExactAlarms()) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
                return
            } catch (_: SecurityException) {
                // Kesin alarm izni sonradan kaldırıldıysa yedek moda düş
            }
        }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    private fun buildRoutinePendingIntent(itemId: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = NotificationHelper.ACTION_REMINDER
            putExtra(NotificationHelper.EXTRA_ITEM_ID, itemId)
        }
        return PendingIntent.getBroadcast(
            context,
            itemId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun buildSnoozePendingIntent(itemId: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = NotificationHelper.ACTION_SNOOZE_REMINDER
            putExtra(NotificationHelper.EXTRA_ITEM_ID, itemId)
        }
        return PendingIntent.getBroadcast(
            context,
            NotificationHelper.SNOOZE_REQUEST_CODE_OFFSET + itemId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun buildFollowUpPendingIntent(itemId: Int, date: String?): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = NotificationHelper.ACTION_FOLLOW_UP_REMINDER
            putExtra(NotificationHelper.EXTRA_ITEM_ID, itemId)
            if (date != null) {
                putExtra(NotificationHelper.EXTRA_DATE, date)
            }
        }
        return PendingIntent.getBroadcast(
            context,
            NotificationHelper.FOLLOW_UP_REQUEST_CODE_OFFSET + itemId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun buildSummaryPendingIntent(): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = NotificationHelper.ACTION_END_OF_DAY_SUMMARY
        }
        return PendingIntent.getBroadcast(
            context,
            NotificationHelper.SUMMARY_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun buildWeeklyReportPendingIntent(): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = NotificationHelper.ACTION_WEEKLY_REPORT
        }
        return PendingIntent.getBroadcast(
            context,
            NotificationHelper.WEEKLY_REPORT_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun buildMorningNotePendingIntent(): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = NotificationHelper.ACTION_DAILY_NOTE
        }
        return PendingIntent.getBroadcast(
            context,
            NotificationHelper.DAILY_NOTE_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    companion object {
        const val SUMMARY_HOUR = 23
        const val SUMMARY_MINUTE = 0

        val WEEKLY_REPORT_DAY: DayOfWeek = DayOfWeek.SUNDAY
        const val WEEKLY_REPORT_HOUR = 20
        const val WEEKLY_REPORT_MINUTE = 0

        const val DEFAULT_MORNING_NOTE_HOUR = 7
        const val DEFAULT_MORNING_NOTE_MINUTE = 40
        private const val MORNING_NOTE_OFFSET_MINUTES = 10

        fun computeMorningNoteTime(wakeTime: String?): Pair<Int, Int> {
            if (wakeTime.isNullOrBlank()) {
                return DEFAULT_MORNING_NOTE_HOUR to DEFAULT_MORNING_NOTE_MINUTE
            }
            val (wakeH, wakeM) = RoutineScheduleGenerator.parseTime(
                hhMm = wakeTime,
                fallbackHour = 7,
                fallbackMinute = 30
            )
            val totalMinutes = (wakeH * 60 + wakeM + MORNING_NOTE_OFFSET_MINUTES) % (24 * 60)
            return (totalMinutes / 60) to (totalMinutes % 60)
        }

        fun computeNextRoutineTriggerMillis(
            hour: Int,
            minute: Int,
            daysMask: Int,
            afterMillis: Long = System.currentTimeMillis(),
            zoneId: ZoneId = ZoneId.systemDefault()
        ): Long? {
            if (daysMask == 0) return null
            val baseDateTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(afterMillis), zoneId)
            val baseDate = baseDateTime.toLocalDate()

            for (dayOffset in 0L..7L) {
                val candidateDate = baseDate.plusDays(dayOffset)
                val dayBit = RoutineItem.bitFor(candidateDate.dayOfWeek)
                if ((daysMask and dayBit) == 0) continue

                val candidate = candidateDate.atTime(hour, minute).atZone(zoneId)
                val candidateMillis = candidate.toInstant().toEpochMilli()
                if (candidateMillis > afterMillis) {
                    return candidateMillis
                }
            }
            return null
        }

        fun computeNextDailyTimeMillis(
            hour: Int,
            minute: Int,
            afterMillis: Long = System.currentTimeMillis(),
            zoneId: ZoneId = ZoneId.systemDefault()
        ): Long {
            val baseDateTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(afterMillis), zoneId)
            var candidate = baseDateTime.toLocalDate().atTime(hour, minute).atZone(zoneId)
            if (candidate.toInstant().toEpochMilli() <= afterMillis) {
                candidate = candidate.plusDays(1)
            }
            return candidate.toInstant().toEpochMilli()
        }

        fun computeNextWeeklyTimeMillis(
            dayOfWeek: DayOfWeek,
            hour: Int,
            minute: Int,
            afterMillis: Long = System.currentTimeMillis(),
            zoneId: ZoneId = ZoneId.systemDefault()
        ): Long {
            val baseDateTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(afterMillis), zoneId)
            val baseDate = baseDateTime.toLocalDate()
            for (dayOffset in 0L..7L) {
                val candidateDate = baseDate.plusDays(dayOffset)
                if (candidateDate.dayOfWeek != dayOfWeek) continue
                val candidate = candidateDate.atTime(hour, minute).atZone(zoneId)
                val candidateMillis = candidate.toInstant().toEpochMilli()
                if (candidateMillis > afterMillis) {
                    return candidateMillis
                }
            }
            return baseDate.plusDays(7).atTime(hour, minute).atZone(zoneId).toInstant().toEpochMilli()
        }
    }
}
