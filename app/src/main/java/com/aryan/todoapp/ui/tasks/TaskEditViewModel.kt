package com.aryan.todoapp.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aryan.todoapp.data.Task
import com.aryan.todoapp.data.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskEditViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskEditUiState())
    val uiState: StateFlow<TaskEditUiState> = _uiState.asStateFlow()

    fun loadTask(taskId: Long) {
        if (_uiState.value.taskId == taskId) return

        _uiState.update { it.copy(isLoading = true, taskId = taskId) }
        viewModelScope.launch {
            val task = repository.getById(taskId)
            if (task != null) {
                _uiState.update {
                    it.copy(
                        title = task.title,
                        isDone = task.isDone,
                        dueAt = task.dueAt,
                        isLoading = false,
                        taskId = task.id
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, taskId = null) }
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
    }

    fun onDoneChange(newIsDone: Boolean) {
        _uiState.update { it.copy(isDone = newIsDone) }
    }

    fun onDueAtChange(newDueAt: Long?) {
        _uiState.update { it.copy(dueAt = newDueAt) }
    }

    fun save() {
        val state = _uiState.value
        if (!state.canSave) return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val existingId = state.taskId
            if (existingId == null) {
                repository.insert(
                    Task(
                        title = state.title.trim(),
                        isDone = state.isDone,
                        dueAt = state.dueAt
                    )
                )
            } else {
                val existing = repository.getById(existingId)
                if (existing != null) {
                    repository.update(
                        existing.copy(
                            title = state.title.trim(),
                            isDone = state.isDone,
                            dueAt = state.dueAt
                        )
                    )
                }
            }
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }
}