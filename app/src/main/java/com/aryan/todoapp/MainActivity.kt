package com.aryan.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aryan.todoapp.ui.tasks.TaskEditScreen
import com.aryan.todoapp.ui.tasks.TaskListScreen
import com.aryan.todoapp.ui.theme.ToDoAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ToDoAppTheme {
                TodoAppNavHost()
            }
        }
    }
}

/**
 * Route definitions. Strings are the "address" of each screen.
 *
 * Using an object keeps them grouped and catches typos (referring to
 * Routes.TaskEdit won't compile if misspelled, while raw strings wouldn't).
 */
private object Routes {
    const val TaskList = "tasks"
    const val TaskEdit = "tasks/edit"          // for "add new"
    const val TaskEditWithId = "tasks/edit/{taskId}"   // for "edit existing"

    // Helper to build the edit-existing route with a concrete id.
    fun taskEdit(taskId: Long) = "tasks/edit/$taskId"
}

@Composable
private fun TodoAppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.TaskList
    ) {

        composable(Routes.TaskList) {
            TaskListScreen(
                onAddTaskClick = {
                    navController.navigate(Routes.TaskEdit)
                },
                onTaskClick = { taskId ->
                    navController.navigate(Routes.taskEdit(taskId))
                }
            )
        }

        composable(Routes.TaskEdit) {
            TaskEditScreen(
                taskId = null,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.TaskEditWithId,
            arguments = listOf(
                navArgument("taskId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId")
            TaskEditScreen(
                taskId = taskId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}