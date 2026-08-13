package com.koasac.flowra.ui.screens.home

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.koasac.flowra.data.local.TaskEntity
import com.koasac.flowra.data.preferences.PreferencesRepository
import com.koasac.flowra.data.repository.TaskRepository
import com.koasac.flowra.di.ServiceLocator
import com.koasac.flowra.domain.model.TaskFilter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val filter: TaskFilter = TaskFilter.ALL,
    val tasks: List<TaskEntity> = emptyList(),
    val totalCount: Int = 0,
    val completedCount: Int = 0,
)

class HomeViewModel(
    private val repo: TaskRepository,
    private val prefs: PreferencesRepository,
) : ViewModel() {

    val state: StateFlow<HomeUiState> =
        combine(repo.observeAll(), prefs.taskFilter) { all, filter ->
            val total = all.size
            val completed = all.count { it.isCompleted }
            val filtered = when (filter) {
                TaskFilter.ALL -> all
                TaskFilter.PENDING -> all.filterNot { it.isCompleted }
                TaskFilter.COMPLETED -> all.filter { it.isCompleted }
            }
            HomeUiState(filter, filtered, total, completed)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )

    fun setFilter(filter: TaskFilter) {
        viewModelScope.launch { prefs.setTaskFilter(filter) }
    }

    fun toggleCompleted(task: TaskEntity) {
        viewModelScope.launch { repo.setCompleted(task.id, !task.isCompleted) }
    }

    companion object {
        fun factory(app: Application) = viewModelFactory {
            initializer {
                HomeViewModel(
                    repo = ServiceLocator.taskRepository(app),
                    prefs = ServiceLocator.preferencesRepository(app),
                )
            }
        }
    }
}
