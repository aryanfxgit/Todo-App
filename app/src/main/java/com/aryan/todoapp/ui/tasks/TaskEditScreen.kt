package com.aryan.todoapp.ui.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(
    taskId: Long?,
    onBack: () -> Unit,
    viewModel: TaskEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(taskId) {
        if (taskId != null) {
            viewModel.loadTask(taskId)
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (taskId == null) "New task" else "Edit task",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text("Task title") },
                placeholder = { Text("What needs doing?") },
                singleLine = false,
                modifier = Modifier.fillMaxWidth()
            )

            DueDateSection(
                dueAt = uiState.dueAt,
                onDueAtChange = viewModel::onDueAtChange
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = uiState.isDone,
                    onCheckedChange = viewModel::onDoneChange
                )
                Text(
                    text = "Mark as done",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            FilledTonalButton(
                onClick = viewModel::save,
                enabled = uiState.canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (uiState.isSaving) "Saving…" else "Save",
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Section on the edit form for picking or clearing a due date.
 * Shows a button that says either "Set due date" (if none) or the formatted date.
 * When clearing is possible, a little X icon appears.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDateSection(
    dueAt: Long?,
    onDueAtChange: (Long?) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var pickedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showTimePicker by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Outlined.DateRange,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = if (dueAt != null) formatDueDate(dueAt) else "Set due date"
            )
        }

        if (dueAt != null) {
            IconButton(onClick = { onDueAtChange(null) }) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Clear due date"
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueAt ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickedDateMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                        showTimePicker = true
                    }
                ) {
                    Text("Next")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        // Default the picker to the current dueAt time if present, otherwise 9:00 AM.
        val existingDateTime = if (dueAt != null) {
            LocalDateTime.ofInstant(Instant.ofEpochMilli(dueAt), ZoneId.systemDefault())
        } else {
            LocalDateTime.now().withHour(9).withMinute(0)
        }
        val timePickerState = rememberTimePickerState(
            initialHour = existingDateTime.hour,
            initialMinute = existingDateTime.minute,
            is24Hour = false
        )

        TimePickerDialog(
            onDismiss = { showTimePicker = false },
            onConfirm = {
                val dateMillis = pickedDateMillis ?: return@TimePickerDialog
                val combined = combineDateAndTime(
                    dateMillis = dateMillis,
                    hour = timePickerState.hour,
                    minute = timePickerState.minute
                )
                onDueAtChange(combined)
                showTimePicker = false
            }
        ) {
            TimePicker(
                state = timePickerState,
                colors = TimePickerDefaults.colors()
            )
        }
    }
}

/**
 * Compose's Material 3 doesn't provide a ready-made TimePickerDialog composable
 * (DatePickerDialog exists, but TimePicker is expected to be placed in a custom container).
 * This wraps our TimePicker in a simple DatePickerDialog-style frame for consistency.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit
) {
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

/** Format an epoch-millis instant as "Mon, 5 May · 3:30 PM" in the device's local timezone. */
private fun formatDueDate(epochMillis: Long): String {
    val localDateTime = LocalDateTime.ofInstant(
        Instant.ofEpochMilli(epochMillis),
        ZoneId.systemDefault()
    )
    val formatter = DateTimeFormatter.ofPattern("EEE, d MMM · h:mm a", Locale.getDefault())
    return localDateTime.format(formatter)
}

/**
 * DatePicker hands us a UTC-midnight epoch millis. We combine that with the hour+minute
 * the user picked, converting everything through the device's local timezone so the final
 * epoch-millis corresponds to "that calendar day at that local time."
 */
private fun combineDateAndTime(dateMillis: Long, hour: Int, minute: Int): Long {
    val zone = ZoneId.systemDefault()
    // DatePicker returns UTC midnight; convert to local date first, then attach the time.
    val localDate = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.of("UTC")).toLocalDate()
    val localDateTime = localDate.atTime(hour, minute)
    return localDateTime.atZone(zone).toInstant().toEpochMilli()
}