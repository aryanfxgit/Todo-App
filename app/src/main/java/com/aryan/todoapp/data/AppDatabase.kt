package com.aryan.todoapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Task::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        /**
         * Migration from version 1 (Phase 1) to version 2 (Phase 2).
         * Adds the nullable `dueAt` column to the tasks table.
         *
         * Nullable columns don't need a default value, so existing rows
         * will have NULL for dueAt, which our Kotlin code treats as
         * "no due date." No data is lost.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN dueAt INTEGER")
            }
        }
    }
}