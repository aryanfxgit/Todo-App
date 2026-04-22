package com.aryan.todoapp.ui.tasks

import com.aryan.todoapp.data.Task

data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
    val sortMode: SortMode = SortMode.DEFAULT
)