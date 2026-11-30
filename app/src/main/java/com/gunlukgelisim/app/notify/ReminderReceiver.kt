package com.gunlukgelisim.app.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gunlukgelisim.app.GunlukGelisimApp
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.data.FutureNoteSelector
import com.gunlukgelisim.app.data.WeeklyReportCalculator
import com.gunlukgelisim.app.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val app = context.applicationContext as? GunlukGelisimApp ?: return
        val container = app.container
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    NotificationHelper.ACTION_REMINDER -> handleRoutineReminder(context, intent, container)
                    NotificationHelper.ACTION_SNOOZE_REMINDER -> handleSnoozeReminder(context, intent, container)
                    NotificationHelper.ACTION_FOLLOW_UP_REMINDER -> handleFollowUpReminder(context, intent, container)
                    NotificationHelper.ACTION_END_OF_DAY_SUMMARY -> handleEndOfDaySummary(context, container)
                    NotificationHelper.ACTION_WEEKLY_REPORT -> handleWeeklyReport(context, container)
                    NotificationHelper.ACTION_DAILY_NOTE -> handleMorningNote(context, container)
                    NotificationHelper.ACTION_MIDNIGHT_REFRESH ->
                        container.alarmScheduler.scheduleMidnightRefresh(
                            afterMillis = System.currentTimeMillis() + 60_000L
                        )
                }
                WidgetUpdater.update(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleRoutineReminder(
        context: Context,
        intent: Intent,
        container: GunlukGelisimApp.AppContainer
    ) {
        val itemId = intent.getIntExtra(NotificationHelper.EXTRA_ITEM_ID, -1)
        if (itemId <= 0) return

        val item = container.repository.getRoutineById(itemId) ?: return
        if (!item.enabled) return

        // Bir sonraki gün/saat alarmını hemen kur (erken tetiklenme sapmasına karşı +60 sn)
        container.alarmScheduler.scheduleRoutineAlarm(
            item = item,
            afterMillis = System.currentTimeMillis() + 60_000L
        )

        val today = DateUtils.today()
        if (!item.isScheduledOn(today.dayOfWeek)) return

        val todayStr = today.toStorageString()
        val settings = container.settingsStore.getSnapshot()
        if (settings.isMutedOn(todayStr)) {
            // Bugün sessiz mod açıkken bildirim gösterme (sonraki alarm yukarıda kuruldu)
            return
        }

        val existingLog = container.repository.getLogByDateAndItem(todayStr, itemId)
        if (existingLog?.completed == true) {
            // Bugün zaten tamamlandıysa bildirim gösterme
            return
        }

        val (completedToday, totalToday) = getTodayProgress(container, today, todayStr)
        NotificationHelper.showRoutineNotification(
            context = context,
            item = item,
            date = todayStr,
            completedToday = completedToday,
            totalToday = totalToday
        )

        // Akıllı tekrar hatırlatma açıksa bir kez ikinci nazik hatırlatma kur
        if (settings.smartFollowUpEnabled) {
            container.alarmScheduler.scheduleFollowUpAlarm(
                itemId = item.id,
                delayMinutes = settings.smartFollowUpDelayMinutes.toLong(),
                date = todayStr
            )
        }
    }

    private suspend fun handleSnoozeReminder(
        context: Context,
        intent: Intent,
        container: GunlukGelisimApp.AppContainer
    ) {
        val itemId = intent.getIntExtra(NotificationHelper.EXTRA_ITEM_ID, -1)
        if (itemId <= 0) return

        val item = container.repository.getRoutineById(itemId) ?: return
        if (!item.enabled) return

        val today = DateUtils.today()
        if (!item.isScheduledOn(today.dayOfWeek)) return

        val todayStr = today.toStorageString()
        val settings = container.settingsStore.getSnapshot()
        if (settings.isMutedOn(todayStr)) return

        val existingLog = container.repository.getLogByDateAndItem(todayStr, itemId)
        if (existingLog?.completed == true) return

        val (completedToday, totalToday) = getTodayProgress(container, today, todayStr)
        NotificationHelper.showRoutineNotification(
            context = context,
            item = item,
            date = todayStr,
            allowSnooze = false,
            completedToday = completedToday,
            totalToday = totalToday
        )
    }

    private suspend fun handleFollowUpReminder(
        context: Context,
        intent: Intent,
        container: GunlukGelisimApp.AppContainer
    ) {
        val itemId = intent.getIntExtra(NotificationHelper.EXTRA_ITEM_ID, -1)
        if (itemId <= 0) return

        val settings = container.settingsStore.getSnapshot()
        if (!settings.smartFollowUpEnabled) return

        val today = DateUtils.today()
        val todayStr = today.toStorageString()
        val scheduledDate = intent.getStringExtra(NotificationHelper.EXTRA_DATE)
        if (scheduledDate != null && scheduledDate != todayStr) return

        if (settings.isMutedOn(todayStr)) return

        val item = container.repository.getRoutineById(itemId) ?: return
        if (!item.enabled) return
        if (!item.isScheduledOn(today.dayOfWeek)) return

        val existingLog = container.repository.getLogByDateAndItem(todayStr, itemId)
        if (existingLog?.completed == true) return

        val (completedToday, totalToday) = getTodayProgress(container, today, todayStr)
        NotificationHelper.showFollowUpNotification(
            context = context,
            item = item,
            date = todayStr,
            completedToday = completedToday,
            totalToday = totalToday
        )
    }

    private suspend fun handleEndOfDaySummary(
        context: Context,
        container: GunlukGelisimApp.AppContainer
    ) {
        val settings = container.settingsStore.getSnapshot()
        if (!settings.endOfDaySummaryEnabled) return

        container.alarmScheduler.scheduleEndOfDaySummary(
            afterMillis = System.currentTimeMillis() + 60_000L
        )

        val today = DateUtils.today()
        val todayStr = today.toStorageString()
        if (settings.isMutedOn(todayStr)) return
        val scheduledToday = container.repository.getEnabledRoutines()
            .filter { it.isScheduledOn(today.dayOfWeek) }
        if (scheduledToday.isEmpty()) return

        val logs = container.repository.getLogsByDate(todayStr)
        val doneIds = logs.filter { it.completed }.map { it.itemId }.toSet()
        val completedCount = scheduledToday.count { it.id in doneIds }

        NotificationHelper.showEndOfDaySummary(
            context = context,
            completedCount = completedCount,
            totalCount = scheduledToday.size
        )
    }

    private suspend fun handleWeeklyReport(
        context: Context,
        container: GunlukGelisimApp.AppContainer
    ) {
        val settings = container.settingsStore.getSnapshot()
        if (!settings.weeklyReportEnabled) return

        // Sonraki pazar 20:00 alarmını hemen kur
        container.alarmScheduler.scheduleWeeklyReport(
            afterMillis = System.currentTimeMillis() + 60_000L
        )

        val today = DateUtils.today()
        val todayStr = today.toStorageString()
        if (settings.isMutedOn(todayStr)) return

        val startDate = today.minusDays(13).toStorageString()
        val routines = container.repository.getEnabledRoutines()
        val logs = container.repository.getLogsInRange(startDate, todayStr)
        val moods = container.repository.getMoodsInRange(startDate, todayStr)

        val summary = WeeklyReportCalculator.calculate(
            routines = routines,
            logs = logs,
            moods = moods,
            endDate = today,
            cutoffTime = LocalTime.now()
        )
        if (!summary.hasScheduledTasks) return

        NotificationHelper.showWeeklyReport(
            context = context,
            completionPct = summary.completionPct,
            bestCategoryName = summary.bestCategory?.category?.statsDisplayName
        )
    }

    private suspend fun handleMorningNote(
        context: Context,
        container: GunlukGelisimApp.AppContainer
    ) {
        val settings = container.settingsStore.getSnapshot()
        if (!settings.morningNoteNotificationEnabled) return

        // Sonraki sabah alarmını hemen kur
        container.alarmScheduler.scheduleMorningNote(
            wakeTime = settings.wakeTime,
            afterMillis = System.currentTimeMillis() + 60_000L
        )

        val today = DateUtils.today()
        val todayStr = today.toStorageString()
        if (settings.isMutedOn(todayStr)) return

        val allNotes = container.repository.getAllFutureNotes()
        val dueNote = FutureNoteSelector.dueForNotification(allNotes, todayStr)
        if (dueNote != null) {
            NotificationHelper.showMorningNoteNotification(
                context = context,
                note = dueNote,
                isDueScheduled = true
            )
            return
        }

        val rotationNote = FutureNoteSelector.rotationNoteForDate(allNotes, today) ?: return
        NotificationHelper.showMorningNoteNotification(
            context = context,
            note = rotationNote,
            isDueScheduled = false
        )
    }

    private suspend fun getTodayProgress(
        container: GunlukGelisimApp.AppContainer,
        today: LocalDate,
        todayStr: String
    ): Pair<Int, Int> {
        val scheduledToday = container.repository.getEnabledRoutines()
            .filter { it.isScheduledOn(today.dayOfWeek) }
        val doneIds = container.repository.getLogsByDate(todayStr)
            .filter { it.completed }
            .map { it.itemId }
            .toSet()
        val completedCount = scheduledToday.count { it.id in doneIds }
        return completedCount to scheduledToday.size
    }
}
