package com.gunlukgelisim.app.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.gunlukgelisim.app.GunlukGelisimApp
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val itemId = intent.getIntExtra(NotificationHelper.EXTRA_ITEM_ID, -1)
        if (itemId <= 0) return

        val date = intent.getStringExtra(NotificationHelper.EXTRA_DATE) ?: DateUtils.todayString()
        val app = context.applicationContext as? GunlukGelisimApp ?: return
        val container = app.container
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val item = container.repository.getRoutineById(itemId)
                val scheduledOnDate = item != null && item.enabled && runCatching {
                    item.isScheduledOn(DateUtils.parseStorageDate(date).dayOfWeek)
                }.getOrDefault(false)
                if (item == null || !scheduledOnDate) {
                    // Silinmiş, kapatılmış ya da o güne planlı olmayan görevin bayat bildirimi
                    container.alarmScheduler.cancelFollowUpAlarm(itemId)
                    NotificationHelper.cancelNotification(context, itemId)
                    return@launch
                }

                when (action) {
                    NotificationHelper.ACTION_MARK_DONE -> {
                        container.alarmScheduler.cancelFollowUpAlarm(itemId)
                        container.repository.toggleCompletion(
                            date = date,
                            itemId = itemId,
                            completed = true,
                            cancelExistingNotification = false
                        )
                        val (completedToday, totalToday) = loadProgress(container, date)
                        NotificationHelper.showCompletedConfirmation(
                            context = context,
                            item = item,
                            completedToday = completedToday,
                            totalToday = totalToday
                        )
                    }

                    NotificationHelper.ACTION_SNOOZE -> {
                        // Ertelenen görevde akıllı tekrar hatırlatma gösterilmesin
                        container.alarmScheduler.cancelFollowUpAlarm(itemId)
                        container.alarmScheduler.scheduleSnoozeAlarm(itemId, delayMinutes = 15L)
                        NotificationHelper.cancelNotification(context, itemId)
                    }

                    NotificationHelper.ACTION_SUBMIT_WORK_HOURS -> {
                        val rawInput = RemoteInput.getResultsFromIntent(intent)
                            ?.getCharSequence(NotificationHelper.KEY_WORK_HOURS_INPUT)
                            ?.toString()
                            .orEmpty()
                        val hours = DateUtils.parseHoursInput(rawInput)
                        if (hours != null) {
                            container.alarmScheduler.cancelFollowUpAlarm(itemId)
                            container.repository.logWorkHours(
                                date = date,
                                itemId = itemId,
                                hours = hours,
                                cancelExistingNotification = false
                            )
                            val (completedToday, totalToday) = loadProgress(container, date)
                            NotificationHelper.showCompletedConfirmation(
                                context = context,
                                item = item,
                                completedToday = completedToday,
                                totalToday = totalToday
                            )
                        } else {
                            val allowSnooze = intent.getBooleanExtra(
                                NotificationHelper.EXTRA_ALLOW_SNOOZE,
                                true
                            )
                            val (completedToday, totalToday) = loadProgress(container, date)
                            NotificationHelper.showRoutineNotification(
                                context = context,
                                item = item,
                                date = date,
                                customBody = "Geçerli bir saat değeri girin (ör. 7,5 veya 8).",
                                allowSnooze = allowSnooze,
                                completedToday = completedToday,
                                totalToday = totalToday
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun loadProgress(
        container: GunlukGelisimApp.AppContainer,
        dateStr: String
    ): Pair<Int, Int> {
        val parsedDate = runCatching { DateUtils.parseStorageDate(dateStr) }
            .getOrDefault(DateUtils.today())
        val scheduled = container.repository.getEnabledRoutines()
            .filter { it.isScheduledOn(parsedDate.dayOfWeek) }
        val doneIds = container.repository.getLogsByDate(parsedDate.toStorageString())
            .filter { it.completed }
            .map { it.itemId }
            .toSet()
        return scheduled.count { it.id in doneIds } to scheduled.size
    }
}
