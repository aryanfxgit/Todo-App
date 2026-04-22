package com.aryan.todoapp.ui.tasks

data class TaskEditUiState(
    val title: String = "",
    val isDone: Boolean = false,
    val dueAt: Long? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val taskId: Long? = null
) {
    val canSave: Boolean
        get() = title.isNotBlank() && !isSaving
}