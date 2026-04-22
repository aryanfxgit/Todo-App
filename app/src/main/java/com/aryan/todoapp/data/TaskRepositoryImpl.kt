package com.aryan.todoapp.data

import com.aryan.todoapp.ui.tasks.SortMode
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao
) : TaskRepository {

    override fun observeAll(sortMode: SortMode): Flow<List<Task>> =
        when (sortMode) {
            SortMode.NEWEST_FIRST -> taskDao.observeAllNewestFirst()
            SortMode.OLDEST_FIRST -> taskDao.observeAllOldestFirst()
            SortMode.DUE_DATE -> taskDao.observeAllByDueDate()
            SortMode.ALPHABETICAL -> taskDao.observeAllAlphabetical()
        }

    override suspend fun getById(id: Long): Task? = taskDao.getById(id)

    override suspend fun insert(task: Task): Long = taskDao.insert(task)

    override suspend fun update(task: Task) = taskDao.update(task)

    override suspend fun delete(task: Task) = taskDao.delete(task)
}