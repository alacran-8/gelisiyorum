package com.gunlukgelisim.app.data

import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.notify.AlarmScheduler
import com.gunlukgelisim.app.notify.NotificationHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class RoutineRepository(
    private val routineDao: RoutineDao,
    private val dailyLogDao: DailyLogDao,
    private val dailyMoodDao: DailyMoodDao,
    private val futureNoteDao: FutureNoteDao,
    private val settingsStore: SettingsStore,
    private val alarmScheduler: AlarmScheduler,
    private val cancelNotification: (Int) -> Unit = {},
    private val onBadgeEarned: (BadgeDefinition) -> Unit = {},
    private val onDataChanged: suspend () -> Unit = {}
) {
    private val seedMutex = Mutex()
    private val badgeMutex = Mutex()

    val settingsFlow: Flow<UserSettings> = settingsStore.settingsFlow

    fun observeRoutines(): Flow<List<RoutineItem>> = routineDao.observeAll()

    fun observeLogsByDate(date: String): Flow<List<DailyLog>> = dailyLogDao.observeByDate(date)

    fun observeAllLogs(): Flow<List<DailyLog>> = dailyLogDao.observeAll()

    fun observeMoodByDate(date: String): Flow<DailyMood?> = dailyMoodDao.observeByDate(date)

    fun observeAllMoods(): Flow<List<DailyMood>> = dailyMoodDao.observeAll()

    fun observeFutureNotes(): Flow<List<FutureNote>> = futureNoteDao.observeAll()

    suspend fun getAllFutureNotes(): List<FutureNote> = futureNoteDao.getAll()

    suspend fun saveFutureNote(note: FutureNote): Int {
        val cleanedText = note.text.trim().take(FutureNote.MAX_TEXT_LENGTH)
        if (cleanedText.isEmpty()) return note.id
        val normalized = note.copy(text = cleanedText)
        return if (normalized.id == 0) {
            futureNoteDao.insert(normalized).toInt()
        } else {
            futureNoteDao.update(normalized)
            normalized.id
        }
    }

    suspend fun deleteFutureNote(note: FutureNote) {
        futureNoteDao.delete(note)
    }

    suspend fun restoreFutureNote(note: FutureNote): Int =
        futureNoteDao.insert(note).toInt()

    suspend fun markFutureNoteDelivered(noteId: Int) {
        futureNoteDao.markDelivered(noteId)
    }

    suspend fun setFutureNoteFavorite(noteId: Int, favorite: Boolean) {
        futureNoteDao.setFavorite(noteId, favorite)
    }

    suspend fun getRoutineById(id: Int): RoutineItem? = routineDao.getById(id)

    suspend fun getLogByDateAndItem(date: String, itemId: Int): DailyLog? =
        dailyLogDao.getByDateAndItem(date, itemId)

    suspend fun getLogsByDate(date: String): List<DailyLog> = dailyLogDao.getByDate(date)

    suspend fun getLogsInRange(startDate: String, endDate: String): List<DailyLog> =
        dailyLogDao.getRange(startDate, endDate)

    suspend fun getMoodByDate(date: String): DailyMood? = dailyMoodDao.getByDate(date)

    suspend fun getMoodsInRange(startDate: String, endDate: String): List<DailyMood> =
        dailyMoodDao.getRange(startDate, endDate)

    suspend fun getEnabledRoutines(): List<RoutineItem> = routineDao.getEnabled()

    suspend fun ensureSeededAndScheduled() {
        seedMutex.withLock {
            val settings = settingsStore.getSnapshot()
            // Mevcut kullanıcıda (onboarding tamamlanmışsa) eksik varsa varsayılanı tamamla;
            // yeni kullanıcıda ilk kurulum akışı kendi kişiselleştirilmiş rutinini oluşturur.
            if (settings.onboardingCompleted && !settings.initialSeedDone && routineDao.count() == 0) {
                routineDao.insertAll(defaultRoutines())
                settingsStore.markInitialSeedDone()
            }
            rescheduleAllAlarms()
            onDataChanged()
        }
    }

    suspend fun completeOnboarding(profile: UserScheduleProfile) {
        seedMutex.withLock {
            val settings = settingsStore.getSnapshot()
            settingsStore.saveScheduleProfile(profile)
            if (!settings.onboardingCompleted) {
                val generated = RoutineScheduleGenerator.buildRoutines(profile)
                val existingCount = routineDao.count()
                if (existingCount == 0) {
                    routineDao.insertAll(generated)
                } else {
                    applyScheduleToExistingRoutines(generated)
                }
                settingsStore.markInitialSeedDone()
                settingsStore.setOnboardingCompleted(true)
            }
            rescheduleAllAlarms()
            onDataChanged()
        }
    }

    suspend fun updateUserName(name: String) {
        settingsStore.setUserName(name)
    }

    suspend fun saveScheduleProfile(profile: UserScheduleProfile) {
        settingsStore.saveScheduleProfile(profile)
        val settings = settingsStore.getSnapshot()
        if (settings.morningNoteNotificationEnabled) {
            alarmScheduler.scheduleMorningNote(profile.wakeTime)
        }
    }

    /**
     * Mevcut rutin görevlerini profil saatlerine göre günceller.
     * Primary key (id) korunarak UPDATE yapılır; böylece DailyLog geçmiş kayıtları silinmez.
     */
    suspend fun regenerateRoutinesFromProfile(profile: UserScheduleProfile) {
        seedMutex.withLock {
            settingsStore.saveScheduleProfile(profile)
            val generated = RoutineScheduleGenerator.buildRoutines(profile)
            applyScheduleToExistingRoutines(generated)
            settingsStore.markInitialSeedDone()
            rescheduleAllAlarms()
            onDataChanged()
        }
    }

    private suspend fun applyScheduleToExistingRoutines(generated: List<RoutineItem>) {
        val existing = routineDao.getAll()
        val matchedIds = mutableSetOf<Int>()
        generated.forEach { target ->
            val match = RoutineScheduleGenerator.findMatchingExisting(
                generated = target,
                existing = existing,
                alreadyMatchedIds = matchedIds
            )
            if (match != null) {
                matchedIds.add(match.id)
                val updated = match.copy(
                    hour = target.hour,
                    minute = target.minute,
                    enabled = target.enabled
                )
                routineDao.update(updated)
                alarmScheduler.cancelSnoozeAlarm(updated.id)
                alarmScheduler.cancelFollowUpAlarm(updated.id)
                if (!updated.enabled) {
                    alarmScheduler.cancelRoutineAlarm(updated.id)
                    cancelNotification(updated.id)
                }
            } else {
                routineDao.insert(target)
            }
        }
    }

    suspend fun toggleCompletion(
        date: String,
        itemId: Int,
        completed: Boolean,
        cancelExistingNotification: Boolean = true
    ) {
        val existing = dailyLogDao.getByDateAndItem(date, itemId)
        val updated = DailyLog(
            date = date,
            itemId = itemId,
            completed = completed,
            completedAt = if (completed) System.currentTimeMillis() else null,
            workHours = existing?.workHours
        )
        dailyLogDao.upsert(updated)
        if (completed && date == DateUtils.todayString()) {
            alarmScheduler.cancelFollowUpAlarm(itemId)
            alarmScheduler.cancelSnoozeAlarm(itemId)
            if (cancelExistingNotification) {
                cancelNotification(itemId)
            }
        }
        if (completed) {
            evaluateAndAwardBadges()
        }
        onDataChanged()
    }

    suspend fun logWorkHours(
        date: String,
        itemId: Int,
        hours: Float,
        cancelExistingNotification: Boolean = true
    ) {
        val safeHours = hours.coerceIn(0f, 24f)
        val updated = DailyLog(
            date = date,
            itemId = itemId,
            completed = safeHours > 0f,
            completedAt = if (safeHours > 0f) System.currentTimeMillis() else null,
            workHours = safeHours
        )
        dailyLogDao.upsert(updated)
        if (safeHours > 0f && date == DateUtils.todayString()) {
            alarmScheduler.cancelFollowUpAlarm(itemId)
            alarmScheduler.cancelSnoozeAlarm(itemId)
            if (cancelExistingNotification) {
                cancelNotification(itemId)
            }
        }
        if (safeHours > 0f) {
            evaluateAndAwardBadges()
        }
        onDataChanged()
    }

    private suspend fun evaluateAndAwardBadges() {
        badgeMutex.withLock {
            val today = DateUtils.today()
            val routines = routineDao.getAll()
            val allLogs = dailyLogDao.getAll()
            val settings = settingsStore.getSnapshot()

            val (currentStreak, longestStreak) = DateUtils.calculateStreaks(routines, allLogs, today)
            val totalCompleted = allLogs.count { it.completed }
            val newlyEarned = BadgeEvaluator.findNewlyEarned(
                currentStreak = currentStreak,
                longestStreak = longestStreak,
                totalCompletedTasks = totalCompleted,
                alreadyEarned = settings.earnedBadges
            )
            if (newlyEarned.isNotEmpty()) {
                settingsStore.recordEarnedBadges(
                    newBadges = newlyEarned,
                    dateStr = today.toStorageString(),
                    queueCelebration = true
                )
                newlyEarned.forEach { badge ->
                    onBadgeEarned(badge)
                }
            }
        }
    }

    suspend fun dismissBadgeCelebration(badgeId: String) {
        settingsStore.dismissBadgeCelebration(badgeId)
    }

    suspend fun saveDailyMood(
        date: String,
        mood: Int,
        energy: Int,
        note: String?
    ) {
        val cleanedNote = note?.trim()?.takeIf { it.isNotEmpty() }
        dailyMoodDao.upsert(
            DailyMood(
                date = date,
                mood = mood.coerceIn(1, 5),
                energy = energy.coerceIn(1, 5),
                note = cleanedNote
            )
        )
        onDataChanged()
    }

    suspend fun saveRoutine(item: RoutineItem): Int {
        val savedItem = if (item.id == 0) {
            val insertedId = routineDao.insert(item).toInt()
            item.copy(id = insertedId)
        } else {
            routineDao.update(item)
            item
        }
        alarmScheduler.cancelSnoozeAlarm(savedItem.id)
        alarmScheduler.cancelFollowUpAlarm(savedItem.id)
        if (savedItem.enabled && savedItem.daysMask != 0) {
            alarmScheduler.scheduleRoutineAlarm(savedItem)
        } else {
            alarmScheduler.cancelRoutineAlarm(savedItem.id)
        }
        onDataChanged()
        return savedItem.id
    }

    suspend fun setRoutineEnabled(item: RoutineItem, enabled: Boolean) {
        val updated = item.copy(enabled = enabled)
        routineDao.update(updated)
        alarmScheduler.cancelSnoozeAlarm(updated.id)
        alarmScheduler.cancelFollowUpAlarm(updated.id)
        if (enabled && updated.daysMask != 0) {
            alarmScheduler.scheduleRoutineAlarm(updated)
        } else {
            alarmScheduler.cancelRoutineAlarm(updated.id)
            cancelNotification(updated.id)
        }
        onDataChanged()
    }

    suspend fun updateRoutineTime(item: RoutineItem, hour: Int, minute: Int) {
        val updated = item.copy(hour = hour, minute = minute)
        routineDao.update(updated)
        alarmScheduler.cancelSnoozeAlarm(updated.id)
        alarmScheduler.cancelFollowUpAlarm(updated.id)
        if (updated.enabled && updated.daysMask != 0) {
            alarmScheduler.scheduleRoutineAlarm(updated)
        } else {
            alarmScheduler.cancelRoutineAlarm(updated.id)
        }
        onDataChanged()
    }

    suspend fun deleteRoutine(item: RoutineItem): List<DailyLog> {
        val backedUpLogs = dailyLogDao.getByItemId(item.id)
        alarmScheduler.cancelRoutineAlarm(item.id)
        alarmScheduler.cancelSnoozeAlarm(item.id)
        alarmScheduler.cancelFollowUpAlarm(item.id)
        cancelNotification(item.id)
        routineDao.delete(item)
        onDataChanged()
        return backedUpLogs
    }

    suspend fun restoreRoutine(item: RoutineItem, logs: List<DailyLog> = emptyList()): Int {
        val insertedId = routineDao.restoreWithLogs(item, logs).toInt()
        val restored = if (item.id == 0) item.copy(id = insertedId) else item
        alarmScheduler.cancelSnoozeAlarm(restored.id)
        alarmScheduler.cancelFollowUpAlarm(restored.id)
        if (restored.enabled && restored.daysMask != 0) {
            alarmScheduler.scheduleRoutineAlarm(restored)
        } else {
            alarmScheduler.cancelRoutineAlarm(restored.id)
        }
        onDataChanged()
        return restored.id
    }

    suspend fun resetToDefaults() {
        val existing = routineDao.getAll()
        existing.forEach {
            alarmScheduler.cancelRoutineAlarm(it.id)
            cancelNotification(it.id)
        }
        routineDao.deleteAll()
        routineDao.insertAll(defaultRoutines())
        settingsStore.markInitialSeedDone()
        rescheduleAllAlarms()
        onDataChanged()
    }

    suspend fun rescheduleAllAlarms() {
        val enabledItems = routineDao.getEnabled()
        enabledItems.forEach { item ->
            if (item.daysMask != 0) {
                alarmScheduler.scheduleRoutineAlarm(item)
            } else {
                alarmScheduler.cancelRoutineAlarm(item.id)
            }
        }
        val settings = settingsStore.getSnapshot()
        if (settings.endOfDaySummaryEnabled) {
            alarmScheduler.scheduleEndOfDaySummary()
        } else {
            alarmScheduler.cancelEndOfDaySummary()
        }
        if (settings.weeklyReportEnabled) {
            alarmScheduler.scheduleWeeklyReport()
        } else {
            alarmScheduler.cancelWeeklyReport()
        }
        if (settings.morningNoteNotificationEnabled) {
            alarmScheduler.scheduleMorningNote(settings.wakeTime)
        } else {
            alarmScheduler.cancelMorningNote()
        }
        alarmScheduler.scheduleMidnightRefresh()
    }

    suspend fun setAppTheme(theme: AppTheme) {
        settingsStore.setAppTheme(theme)
        onDataChanged()
    }

    suspend fun setAccentColor(accent: AccentColor) {
        settingsStore.setAccentColor(accent)
        onDataChanged()
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        settingsStore.setDynamicColor(enabled)
        onDataChanged()
    }

    suspend fun setDailyWorkGoalHours(hours: Float) = settingsStore.setDailyWorkGoalHours(hours)

    suspend fun setEndOfDaySummaryEnabled(enabled: Boolean) {
        settingsStore.setEndOfDaySummaryEnabled(enabled)
        if (enabled) {
            alarmScheduler.scheduleEndOfDaySummary()
        } else {
            alarmScheduler.cancelEndOfDaySummary()
        }
    }

    suspend fun setSmartFollowUpEnabled(enabled: Boolean) {
        settingsStore.setSmartFollowUpEnabled(enabled)
        if (!enabled) {
            routineDao.getAll().forEach { alarmScheduler.cancelFollowUpAlarm(it.id) }
        }
    }

    suspend fun setSmartFollowUpDelayMinutes(minutes: Int) {
        settingsStore.setSmartFollowUpDelayMinutes(minutes)
    }

    suspend fun setWeeklyReportEnabled(enabled: Boolean) {
        settingsStore.setWeeklyReportEnabled(enabled)
        if (enabled) {
            alarmScheduler.scheduleWeeklyReport()
        } else {
            alarmScheduler.cancelWeeklyReport()
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) =
        settingsStore.setOnboardingCompleted(completed)

    suspend fun setMutedForToday(
        muted: Boolean,
        todayStr: String = DateUtils.todayString()
    ) {
        settingsStore.setMutedDate(if (muted) todayStr else null)
        if (muted) {
            routineDao.getEnabled().forEach {
                alarmScheduler.cancelFollowUpAlarm(it.id)
                cancelNotification(it.id)
            }
            cancelNotification(NotificationHelper.DAILY_NOTE_NOTIFICATION_ID)
        }
    }

    suspend fun markDayCelebrated(dateStr: String) {
        settingsStore.setCelebratedDate(dateStr)
    }

    suspend fun setShowNotesOnToday(enabled: Boolean) {
        settingsStore.setShowNotesOnToday(enabled)
    }

    suspend fun setMorningNoteNotificationEnabled(enabled: Boolean) {
        settingsStore.setMorningNoteNotificationEnabled(enabled)
        if (enabled) {
            val settings = settingsStore.getSnapshot()
            alarmScheduler.scheduleMorningNote(settings.wakeTime)
        } else {
            alarmScheduler.cancelMorningNote()
            cancelNotification(NotificationHelper.DAILY_NOTE_NOTIFICATION_ID)
        }
    }

    companion object {
        fun defaultRoutines(): List<RoutineItem> = listOf(
            RoutineItem(
                title = "Kahvaltı",
                category = Category.BESLENME,
                hour = 8,
                minute = 0
            ),
            RoutineItem(
                title = "İş başlangıcı",
                category = Category.IS,
                hour = 9,
                minute = 0
            ),
            RoutineItem(
                title = "Rutin hareket (esneme / kısa yürüyüş)",
                category = Category.HAREKET,
                hour = 10,
                minute = 30
            ),
            RoutineItem(
                title = "Öğle yemeği",
                category = Category.BESLENME,
                hour = 13,
                minute = 0
            ),
            RoutineItem(
                title = "Özel aktivite",
                category = Category.OZEL,
                hour = 16,
                minute = 0
            ),
            RoutineItem(
                title = "Spor",
                category = Category.SPOR,
                hour = 18,
                minute = 0
            ),
            RoutineItem(
                title = "Akşam yemeği",
                category = Category.BESLENME,
                hour = 19,
                minute = 0
            ),
            RoutineItem(
                title = "Bugün kaç saat çalıştın?",
                category = Category.IS,
                hour = 20,
                minute = 30,
                type = RoutineType.WORK_LOG
            ),
            RoutineItem(
                title = "Kişisel gelişim (okuma / öğrenme)",
                category = Category.GELISIM,
                hour = 21,
                minute = 0
            ),
            RoutineItem(
                title = "Kişisel bakım",
                category = Category.BAKIM,
                hour = 22,
                minute = 30
            )
        )
    }
}
