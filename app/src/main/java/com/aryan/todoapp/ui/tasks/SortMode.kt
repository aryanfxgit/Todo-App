package com.aryan.todoapp.ui.tasks

/**
 * How the task list is ordered on screen.
 * Each value maps to a specific DAO query in TaskDao.
 */
enum class SortMode(val displayName: String) {
    NEWEST_FIRST("Newest first"),
    OLDEST_FIRST("Oldest first"),
    DUE_DATE("Due date"),
    ALPHABETICAL("A to Z");

    companion object {
        val DEFAULT = NEWEST_FIRST
    }
}