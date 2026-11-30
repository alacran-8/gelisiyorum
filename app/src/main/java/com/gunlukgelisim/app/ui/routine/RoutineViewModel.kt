package com.gunlukgelisim.app.ui.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gunlukgelisim.app.data.Category
import com.gunlukgelisim.app.data.DailyLog
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class RoutineUiState(
    val isLoading: Boolean = true,
    val groupedRoutines: List<Pair<Category, List<RoutineItem>>> = emptyList(),
    val totalCount: Int = 0
)

class RoutineViewModel(
    private val repository: RoutineRepository
) : ViewModel() {

    val uiState: StateFlow<RoutineUiState> = repository.observeRoutines()
        .map { items ->
            val orderedCategories = listOf(Category.KENDI) +
                Category.entries.filter { it != Category.KENDI }
            val grouped = orderedCategories.mapNotNull { category ->
                val list = items
                    .filter { it.category == category }
                    .sortedWith(compareBy<RoutineItem> { it.hour }.thenBy { it.minute }.thenBy { it.id })
                if (list.isEmpty()) null else category to list
            }
            RoutineUiState(
                isLoading = false,
                groupedRoutines = grouped,
                totalCount = items.size
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RoutineUiState()
        )

    fun saveRoutine(item: RoutineItem) {
        viewModelScope.launch {
            repository.saveRoutine(item)
        }
    }

    fun toggleEnabled(item: RoutineItem, enabled: Boolean) {
        viewModelScope.launch {
            repository.setRoutineEnabled(item, enabled)
        }
    }

    fun updateTime(item: RoutineItem, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateRoutineTime(item, hour, minute)
        }
    }

    private var pendingDelete: Job? = null
    private var lastDeletedLogs: Pair<Int, List<DailyLog>>? = null

    fun deleteRoutine(item: RoutineItem) {
        val previous = pendingDelete
        pendingDelete = viewModelScope.launch {
            previous?.join()
            val backedUpLogs = repository.deleteRoutine(item)
            lastDeletedLogs = item.id to backedUpLogs
        }
    }

    fun restoreRoutine(item: RoutineItem) {
        val deleteJob = pendingDelete
        viewModelScope.launch {
            deleteJob?.join()
            val backup = lastDeletedLogs?.takeIf { it.first == item.id }?.second.orEmpty()
            lastDeletedLogs = null
            repository.restoreRoutine(item, backup)
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            repository.resetToDefaults()
        }
    }

    companion object {
        fun factory(repository: RoutineRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RoutineViewModel(repository) as T
                }
            }
    }
}
