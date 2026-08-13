package com.koasac.flowra.ui.screens.addedit

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.koasac.flowra.data.local.TaskEntity
import com.koasac.flowra.data.repository.TaskRepository
import com.koasac.flowra.di.ServiceLocator
import com.koasac.flowra.domain.model.Category
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditUiState(
    val id: Long = 0L,
    val title: String = "",
    val description: String = "",
    val category: Category = Category.PERSONAL,
    val dueDateMillis: Long? = null,
    val isCompleted: Boolean = false,
    val isLoading: Boolean = false,
    val saved: Boolean = false,
) {
    val canSave: Boolean get() = title.trim().isNotEmpty()
    val isEditing: Boolean get() = id > 0L
}

class AddEditTaskViewModel(
    private val repo: TaskRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditUiState())
    val state: StateFlow<AddEditUiState> = _state.asStateFlow()

    fun load(taskId: Long?) {
        if (taskId == null) {
            _state.value = AddEditUiState()
            return
        }
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val task = repo.getById(taskId)
            if (task != null) {
                _state.value = AddEditUiState(
                    id = task.id,
                    title = task.title,
                    description = task.description,
                    category = Category.fromName(task.category),
                    dueDateMillis = task.dueDateMillis,
                    isCompleted = task.isCompleted,
                    isLoading = false,
                )
            } else {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onTitleChange(value: String) = _state.update { it.copy(title = value) }
    fun onDescriptionChange(value: String) = _state.update { it.copy(description = value) }
    fun onCategoryChange(value: Category) = _state.update { it.copy(category = value) }
    fun onDateChange(value: Long?) = _state.update { it.copy(dueDateMillis = value) }

    fun save() {
        val s = _state.value
        if (!s.canSave) return
        viewModelScope.launch {
            repo.upsert(
                TaskEntity(
                    id = s.id,
                    title = s.title.trim(),
                    description = s.description.trim(),
                    category = s.category.name,
                    dueDateMillis = s.dueDateMillis,
                    isCompleted = s.isCompleted,
                    createdAt = 0L,
                    updatedAt = 0L,
                )
            )
            _state.update { it.copy(saved = true) }
        }
    }

    companion object {
        fun factory(app: Application) = viewModelFactory {
            initializer {
                AddEditTaskViewModel(repo = ServiceLocator.taskRepository(app))
            }
        }
    }
}
