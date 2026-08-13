package com.koasac.flowra.ui.screens.detail

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.koasac.flowra.data.local.TaskEntity
import com.koasac.flowra.data.repository.TaskRepository
import com.koasac.flowra.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskDetailViewModel(
    private val repo: TaskRepository,
) : ViewModel() {

    private val idFlow = MutableStateFlow<Long?>(null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val task: StateFlow<TaskEntity?> = idFlow.flatMapLatest { id ->
        if (id == null) kotlinx.coroutines.flow.flowOf(null) else repo.observeById(id)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted

    fun load(taskId: Long) { idFlow.value = taskId }

    fun toggleCompleted() {
        val current = task.value ?: return
        viewModelScope.launch { repo.setCompleted(current.id, !current.isCompleted) }
    }

    fun delete() {
        val current = task.value ?: return
        viewModelScope.launch {
            repo.delete(current)
            _deleted.value = true
        }
    }

    companion object {
        fun factory(app: Application) = viewModelFactory {
            initializer { TaskDetailViewModel(repo = ServiceLocator.taskRepository(app)) }
        }
    }
}
