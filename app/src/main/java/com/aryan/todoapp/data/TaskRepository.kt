package com.aryan.todoapp.data

import com.aryan.todoapp.ui.tasks.SortMode
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    fun observeAll(sortMode: SortMode): Flow<List<Task>>

    suspend fun getById(id: Long): Task?

    suspend fun insert(task: Task): Long

    suspend fun update(task: Task)

    suspend fun delete(task: Task)
}