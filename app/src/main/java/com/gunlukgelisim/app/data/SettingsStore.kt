package com.gunlukgelisim.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gunluk_gelisim_settings"
)

enum class AppTheme(val displayName: String) {
    GRAFIT("Grafit"),
    SIYAH("Siyah"),
    ACIK("Açık"),
    SISTEM("Sistem")
}

enum class AccentColor(val displayName: String) {
    NANE("Nane"),
    TURKUAZ("Turkuaz"),
    MAVI("Mavi"),
    MOR("Mor"),
    AMBER("Amber"),
    GUL("Gül")
}

data class UserSettings(
    val appTheme: AppTheme = AppTheme.GRAFIT,
    val accentColor: AccentColor = AccentColor.NANE,
    val dynamicColor: Boolean = false,
    val dailyWorkGoalHours: Float = 8f,
    val endOfDaySummaryEnabled: Boolean = true,
    val smartFollowUpEnabled: Boolean = true,
    val smartFollowUpDelayMinutes: Int = 30,
    val weeklyReportEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val initialSeedDone: Boolean = false,
    val mutedDate: String? = null,
    val userName: String = "",
    val wakeTime: String = UserScheduleProfile.DEFAULT_WAKE_TIME,
    val sleepTime: String = UserScheduleProfile.DEFAULT_SLEEP_TIME,
    val works: Boolean = true,
    val workStart: String = UserScheduleProfile.DEFAULT_WORK_START,
    val workEnd: String = UserScheduleProfile.DEFAULT_WORK_END,
    val earnedBadges: Map<String, String> = emptyMap(),
    val pendingBadgeCelebrations: List<String> = emptyList(),
    val celebratedDate: String? = null,
    val showNotesOnToday: Boolean = true,
    val morningNoteNotificationEnabled: Boolean = true
) {
    fun isMutedOn(dateStr: String): Boolean = mutedDate == dateStr

    fun scheduleProfile(): UserScheduleProfile = UserScheduleProfile(
        userName = userName,
        wakeTime = wakeTime,
        sleepTime = sleepTime,
        works = works,
        workStart = workStart,
        workEnd = workEnd
    )
}

class SettingsStore(private val context: Context) {

    private object Keys {
        val APP_THEME = stringPreferencesKey("app_theme")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val LEGACY_THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val DAILY_WORK_GOAL_HOURS = floatPreferencesKey("daily_work_goal_hours")
        val END_OF_DAY_SUMMARY = booleanPreferencesKey("end_of_day_summary")
        val SMART_FOLLOW_UP_ENABLED = booleanPreferencesKey("smart_follow_up_enabled")
        val SMART_FOLLOW_UP_DELAY_MINUTES = intPreferencesKey("smart_follow_up_delay_minutes")
        val WEEKLY_REPORT_ENABLED = booleanPreferencesKey("weekly_report_enabled")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val INITIAL_SEED_DONE = booleanPreferencesKey("initial_seed_done")
        val MUTED_DATE = stringPreferencesKey("muted_date")
        val USER_NAME = stringPreferencesKey("user_name")
        val WAKE_TIME = stringPreferencesKey("wake_time")
        val SLEEP_TIME = stringPreferencesKey("sleep_time")
        val WORKS = booleanPreferencesKey("works")
        val WORK_START = stringPreferencesKey("work_start")
        val WORK_END = stringPreferencesKey("work_end")
        val EARNED_BADGES = stringPreferencesKey("earned_badges")
        val PENDING_BADGE_CELEBRATIONS = stringPreferencesKey("pending_badge_celebrations")
        val CELEBRATED_DATE = stringPreferencesKey("celebrated_date")
        val SHOW_NOTES_ON_TODAY = booleanPreferencesKey("show_notes_on_today")
        val MORNING_NOTE_NOTIFICATION = booleanPreferencesKey("morning_note_notification")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { prefs ->
            val resolvedTheme = resolveAppTheme(
                storedTheme = prefs[Keys.APP_THEME],
                legacyThemeMode = prefs[Keys.LEGACY_THEME_MODE]
            )
            val accentName = prefs[Keys.ACCENT_COLOR] ?: AccentColor.NANE.name
            val rawDelay = prefs[Keys.SMART_FOLLOW_UP_DELAY_MINUTES] ?: 30
            val validDelay = if (rawDelay in ALLOWED_FOLLOW_UP_DELAYS) rawDelay else 30
            UserSettings(
                appTheme = resolvedTheme,
                accentColor = runCatching { AccentColor.valueOf(accentName) }.getOrDefault(AccentColor.NANE),
                dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
                dailyWorkGoalHours = prefs[Keys.DAILY_WORK_GOAL_HOURS] ?: 8f,
                endOfDaySummaryEnabled = prefs[Keys.END_OF_DAY_SUMMARY] ?: true,
                smartFollowUpEnabled = prefs[Keys.SMART_FOLLOW_UP_ENABLED] ?: true,
                smartFollowUpDelayMinutes = validDelay,
                weeklyReportEnabled = prefs[Keys.WEEKLY_REPORT_ENABLED] ?: true,
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                initialSeedDone = prefs[Keys.INITIAL_SEED_DONE] ?: false,
                mutedDate = prefs[Keys.MUTED_DATE],
                userName = prefs[Keys.USER_NAME].orEmpty(),
                wakeTime = prefs[Keys.WAKE_TIME] ?: UserScheduleProfile.DEFAULT_WAKE_TIME,
                sleepTime = prefs[Keys.SLEEP_TIME] ?: UserScheduleProfile.DEFAULT_SLEEP_TIME,
                works = prefs[Keys.WORKS] ?: true,
                workStart = prefs[Keys.WORK_START] ?: UserScheduleProfile.DEFAULT_WORK_START,
                workEnd = prefs[Keys.WORK_END] ?: UserScheduleProfile.DEFAULT_WORK_END,
                earnedBadges = BadgeEvaluator.decodeEarnedBadges(prefs[Keys.EARNED_BADGES]),
                pendingBadgeCelebrations = BadgeEvaluator.decodeBadgeIdList(prefs[Keys.PENDING_BADGE_CELEBRATIONS]),
                celebratedDate = prefs[Keys.CELEBRATED_DATE],
                showNotesOnToday = prefs[Keys.SHOW_NOTES_ON_TODAY] ?: true,
                morningNoteNotificationEnabled = prefs[Keys.MORNING_NOTE_NOTIFICATION] ?: true
            )
        }

    suspend fun getSnapshot(): UserSettings = settingsFlow.first()

    suspend fun setAppTheme(theme: AppTheme) {
        context.settingsDataStore.edit { it[Keys.APP_THEME] = theme.name }
    }

    suspend fun setAccentColor(accent: AccentColor) {
        context.settingsDataStore.edit { it[Keys.ACCENT_COLOR] = accent.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setDailyWorkGoalHours(hours: Float) {
        context.settingsDataStore.edit { it[Keys.DAILY_WORK_GOAL_HOURS] = hours.coerceIn(0.5f, 16f) }
    }

    suspend fun setEndOfDaySummaryEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.END_OF_DAY_SUMMARY] = enabled }
    }

    suspend fun setSmartFollowUpEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SMART_FOLLOW_UP_ENABLED] = enabled }
    }

    suspend fun setSmartFollowUpDelayMinutes(minutes: Int) {
        val valid = if (minutes in ALLOWED_FOLLOW_UP_DELAYS) minutes else 30
        context.settingsDataStore.edit { it[Keys.SMART_FOLLOW_UP_DELAY_MINUTES] = valid }
    }

    suspend fun setWeeklyReportEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.WEEKLY_REPORT_ENABLED] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.settingsDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun markInitialSeedDone() {
        context.settingsDataStore.edit { it[Keys.INITIAL_SEED_DONE] = true }
    }

    suspend fun setUserName(name: String) {
        context.settingsDataStore.edit { it[Keys.USER_NAME] = name.trim() }
    }

    suspend fun saveScheduleProfile(profile: UserScheduleProfile) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = profile.userName.trim()
            prefs[Keys.WAKE_TIME] = profile.wakeTime
            prefs[Keys.SLEEP_TIME] = profile.sleepTime
            prefs[Keys.WORKS] = profile.works
            prefs[Keys.WORK_START] = profile.workStart
            prefs[Keys.WORK_END] = profile.workEnd
        }
    }

    suspend fun recordEarnedBadges(
        newBadges: List<BadgeDefinition>,
        dateStr: String,
        queueCelebration: Boolean = true
    ) {
        if (newBadges.isEmpty()) return
        context.settingsDataStore.edit { prefs ->
            val currentMap = BadgeEvaluator.decodeEarnedBadges(prefs[Keys.EARNED_BADGES]).toMutableMap()
            val pending = BadgeEvaluator.decodeBadgeIdList(prefs[Keys.PENDING_BADGE_CELEBRATIONS]).toMutableList()
            newBadges.forEach { badge ->
                if (badge.id !in currentMap) {
                    currentMap[badge.id] = dateStr
                    if (queueCelebration && badge.id !in pending) {
                        pending.add(badge.id)
                    }
                }
            }
            prefs[Keys.EARNED_BADGES] = BadgeEvaluator.encodeEarnedBadges(currentMap)
            prefs[Keys.PENDING_BADGE_CELEBRATIONS] = BadgeEvaluator.encodeBadgeIdList(pending)
        }
    }

    suspend fun dismissBadgeCelebration(badgeId: String) {
        context.settingsDataStore.edit { prefs ->
            val pending = BadgeEvaluator.decodeBadgeIdList(prefs[Keys.PENDING_BADGE_CELEBRATIONS])
                .filterNot { it == badgeId }
            if (pending.isEmpty()) {
                prefs.remove(Keys.PENDING_BADGE_CELEBRATIONS)
            } else {
                prefs[Keys.PENDING_BADGE_CELEBRATIONS] = BadgeEvaluator.encodeBadgeIdList(pending)
            }
        }
    }

    suspend fun setMutedDate(date: String?) {
        context.settingsDataStore.edit { prefs ->
            if (date == null) {
                prefs.remove(Keys.MUTED_DATE)
            } else {
                prefs[Keys.MUTED_DATE] = date
            }
        }
    }

    suspend fun setCelebratedDate(date: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CELEBRATED_DATE] = date
        }
    }

    suspend fun setShowNotesOnToday(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SHOW_NOTES_ON_TODAY] = enabled
        }
    }

    suspend fun setMorningNoteNotificationEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.MORNING_NOTE_NOTIFICATION] = enabled
        }
    }

    internal companion object {
        val ALLOWED_FOLLOW_UP_DELAYS: List<Int> = listOf(15, 30, 60)

        fun resolveAppTheme(storedTheme: String?, legacyThemeMode: String?): AppTheme {
            if (storedTheme != null) {
                return runCatching { AppTheme.valueOf(storedTheme) }.getOrDefault(AppTheme.GRAFIT)
            }
            return when (legacyThemeMode) {
                "SYSTEM" -> AppTheme.SISTEM
                "LIGHT" -> AppTheme.ACIK
                "DARK" -> AppTheme.GRAFIT
                else -> AppTheme.GRAFIT
            }
        }
    }
}
