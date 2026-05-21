package com.qizhi.pwt.ui.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.qizhi.pwt.data.remote.dto.TimeEntryResponse
import com.qizhi.pwt.ui.theme.StatusPending
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeEntryScreen(
    onNavigateBack: () -> Unit,
    onNavigateBackWithResult: () -> Unit = {},
    viewModel: TimeEntryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is TimeEntryEvent.ShowSnackbar -> {
                    val isError = event.message.contains("error", true) ||
                            event.message.contains("fail", true) ||
                            event.message.contains("lost", true) ||
                            event.message.contains("Validation", false)
                    if (isError) {
                        val result = snackbarHostState.showSnackbar(
                            message = event.message,
                            actionLabel = "Retry"
                        )
                        if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                            viewModel.submitEntry()
                        }
                    } else {
                        snackbarHostState.showSnackbar(event.message)
                    }
                    viewModel.clearEvent()
                }
                is TimeEntryEvent.EntrySubmitted -> {
                    snackbarHostState.showSnackbar("Logged! ✅")
                    viewModel.clearEvent()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val title = when {
                        uiState.editingEntryId != null -> "Edit Entry"
                        uiState.selectedProjectId != null -> "Log Hours"
                        else -> "My Projects"
                    }
                    Text(title)
                },
                navigationIcon = {
                    IconButton(onClick = {
                        when {
                            uiState.editingEntryId != null -> viewModel.cancelEdit()
                            uiState.selectedProjectId != null -> viewModel.deselectProject()
                            else -> onNavigateBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.error != null && uiState.assignedProjects.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.error ?: "Unknown error",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedButton(onClick = { viewModel.loadInitialData() }) {
                            Text("Retry")
                        }
                    }
                }
                uiState.editingEntryId != null -> {
                    TimeEntryForm(
                        hours = uiState.hours,
                        note = uiState.note,
                        isSubmitting = uiState.isSubmitting,
                        onHoursChange = { viewModel.setHours(it) },
                        onNoteChange = { viewModel.setNote(it) },
                        onSubmit = { viewModel.updateEntry() },
                        submitLabel = "Save",
                        showCancel = true,
                        onCancel = { viewModel.cancelEdit() }
                    )
                }
                uiState.selectedProjectId != null -> {
                    TimeEntryForm(
                        hours = uiState.hours,
                        note = uiState.note,
                        isSubmitting = uiState.isSubmitting,
                        onHoursChange = { viewModel.setHours(it) },
                        onNoteChange = { viewModel.setNote(it) },
                        onSubmit = { viewModel.submitEntry() }
                    )
                }
                else -> {
                    ProjectSelectionContent(
                        assignedProjects = uiState.assignedProjects,
                        todayEntries = uiState.todayEntries,
                        isRefreshing = uiState.isRefreshing,
                        entryDate = uiState.entryDate,
                        onRefresh = { viewModel.refresh() },
                        onProjectClick = { viewModel.selectProject(it) },
                        onDateSelected = { viewModel.setEntryDate(it) },
                        onNavigateBack = onNavigateBack,
                        onEdit = { viewModel.startEdit(it) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProjectSelectionContent(
    assignedProjects: List<com.qizhi.pwt.data.remote.dto.UserProjectResponse>,
    todayEntries: List<TimeEntryResponse>,
    isRefreshing: Boolean,
    entryDate: String,
    onRefresh: () -> Unit,
    onProjectClick: (Long) -> Unit,
    onDateSelected: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onEdit: ((Long) -> Unit)? = null
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = try {
            LocalDate.parse(entryDate)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis()
        },
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis <= System.currentTimeMillis()
            override fun isSelectableYear(year: Int): Boolean =
                year <= LocalDate.now().year
        }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        onDateSelected(date.format(DateTimeFormatter.ISO_LOCAL_DATE))
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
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

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            // Date header (tappable)
            item {
                val displayDate = try {
                    LocalDate.parse(entryDate)
                        .format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                } catch (e: Exception) {
                    entryDate
                }
                Text(
                    text = displayDate,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { showDatePicker = true }
                        .padding(vertical = 8.dp)
                )
            }

            // Project cards
            item {
                Text(
                    text = "My Projects",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
            }

            if (assignedProjects.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No projects assigned yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(assignedProjects, key = { it.id }) { project ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProjectClick(project.id) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp)
                        ) {
                            // Left-border accent
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(80.dp)
                                    .align(Alignment.CenterStart)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
                            ) {
                                Text(
                                    text = project.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = project.code,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { onProjectClick(project.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Log Time")
                                }
                            }
                        }
                    }
                }
            }

            // Today's entries section
            item {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Today's Entries",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
            }

            if (todayEntries.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "No entries today",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(todayEntries, key = { it.id }) { entry ->
                    EntryCard(entry = entry, onEdit = onEdit)
                }
            }

            // Done button
            if (assignedProjects.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Done")
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun EntryCard(entry: TimeEntryResponse, onEdit: ((Long) -> Unit)? = null) {
    val statusColor = when (entry.status) {
        "APPROVED" -> com.qizhi.pwt.ui.theme.StatusApproved
        "REJECTED" -> com.qizhi.pwt.ui.theme.StatusRejected
        else -> StatusPending
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .align(Alignment.CenterStart)
                        .background(statusColor)
                        .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.projectName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${entry.durationMinutes / 60}h ${entry.durationMinutes % 60}m" +
                                    if (entry.note != null) " · ${entry.note}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = statusColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = entry.status,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            when (entry.status) {
                "APPROVED" -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = com.qizhi.pwt.ui.theme.StatusApproved.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "Approved — cannot be modified",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = com.qizhi.pwt.ui.theme.StatusApproved,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                else -> {
                    if (onEdit != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 16.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = { onEdit(entry.id) },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Edit")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeEntryForm(
    hours: String,
    note: String,
    isSubmitting: Boolean,
    onHoursChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSubmit: () -> Unit,
    submitLabel: String = "Submit",
    showCancel: Boolean = false,
    onCancel: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hours display
        Text(
            text = "${if (hours.isBlank()) "0.0" else hours} h",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 48.sp
            ),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )

        // Preset hour buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("1", "2", "4", "8").forEach { preset ->
                val isSelected = hours == preset
                Button(
                    onClick = { onHoursChange(preset) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = if (isSelected) {
                        ButtonDefaults.filledTonalButtonColors()
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    }
                ) {
                    Text(
                        text = "${preset}h",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Numeric keypad
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (row in listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf(".", "0", "⌫"))) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val isBackspace = key == "⌫"
                        val isDecimal = key == "."
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .size(64.dp)
                                .clip(CircleShape)
                                .clickable {
                                    when {
                                        isBackspace -> {
                                            if (hours.length > 1) onHoursChange(hours.dropLast(1))
                                            else onHoursChange("")
                                        }
                                        isDecimal -> {
                                            if (!hours.contains(".")) onHoursChange(hours + ".")
                                        }
                                        else -> onHoursChange(hours + key)
                                    }
                                }
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Optional note
        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text("Add a note...") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2,
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(Modifier.height(16.dp))

        // Cancel button (only in edit mode)
        if (showCancel) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Cancel")
            }
            Spacer(Modifier.height(8.dp))
        }

        // Submit/Save button
        Button(
            onClick = onSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = !isSubmitting,
            shape = RoundedCornerShape(8.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(submitLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
