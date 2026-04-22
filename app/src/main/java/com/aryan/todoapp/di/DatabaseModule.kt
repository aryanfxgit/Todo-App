package com.aryan.todoapp.di

import android.content.Context
import androidx.room.Room
import com.aryan.todoapp.data.AppDatabase
import com.aryan.todoapp.data.TaskDao
import com.aryan.todoapp.data.TaskRepository
import com.aryan.todoapp.data.TaskRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "todo-database.db"
    )
        .addMigrations(AppDatabase.MIGRATION_1_2)
        .build()

    @Provides
    fun provideTaskDao(database: AppDatabase): TaskDao =
        database.taskDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTaskRepository(
        impl: TaskRepositoryImpl
    ): TaskRepository
}