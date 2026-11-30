package com.gunlukgelisim.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gunlukgelisim.app.data.AccentColor
import com.gunlukgelisim.app.data.AppTheme
import com.gunlukgelisim.app.data.FutureNote
import com.gunlukgelisim.app.data.RoutineRepository
import com.gunlukgelisim.app.data.UserScheduleProfile
import com.gunlukgelisim.app.data.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: RoutineRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings()
        )

    val futureNotes: StateFlow<List<FutureNote>> = repository.observeFutureNotes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun setAppTheme(theme: AppTheme) {
        viewModelScope.launch { repository.setAppTheme(theme) }
    }

    fun setAccentColor(accent: AccentColor) {
        viewModelScope.launch { repository.setAccentColor(accent) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.setDynamicColor(enabled) }
    }

    fun setDailyWorkGoalHours(hours: Float) {
        viewModelScope.launch { repository.setDailyWorkGoalHours(hours) }
    }

    fun setEndOfDaySummaryEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setEndOfDaySummaryEnabled(enabled) }
    }

    fun setSmartFollowUpEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSmartFollowUpEnabled(enabled) }
    }

    fun setSmartFollowUpDelayMinutes(minutes: Int) {
        viewModelScope.launch { repository.setSmartFollowUpDelayMinutes(minutes) }
    }

    fun setWeeklyReportEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setWeeklyReportEnabled(enabled) }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch { repository.updateUserName(name) }
    }

    fun saveScheduleProfile(profile: UserScheduleProfile) {
        viewModelScope.launch { repository.saveScheduleProfile(profile) }
    }

    fun regenerateRoutinesFromProfile(profile: UserScheduleProfile) {
        viewModelScope.launch { repository.regenerateRoutinesFromProfile(profile) }
    }

    fun setShowNotesOnToday(enabled: Boolean) {
        viewModelScope.launch { repository.setShowNotesOnToday(enabled) }
    }

    fun setMorningNoteNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setMorningNoteNotificationEnabled(enabled) }
    }

    fun saveFutureNote(note: FutureNote) {
        viewModelScope.launch { repository.saveFutureNote(note) }
    }

    fun deleteFutureNote(note: FutureNote) {
        viewModelScope.launch { repository.deleteFutureNote(note) }
    }

    fun restoreFutureNote(note: FutureNote) {
        viewModelScope.launch { repository.restoreFutureNote(note) }
    }

    fun toggleFutureNoteFavorite(note: FutureNote) {
        viewModelScope.launch { repository.setFutureNoteFavorite(note.id, !note.favorite) }
    }

    fun resetToDefaults() {
        viewModelScope.launch { repository.resetToDefaults() }
    }

    companion object {
        fun factory(repository: RoutineRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(repository) as T
                }
            }
    }
}
