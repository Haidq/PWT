package com.qizhi.pwt.ui.export

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportBottomSheet(
    isPmo: Boolean,
    onDismiss: () -> Unit,
    viewModel: ExportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.initialize(isPmo)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ExportEvent.ExportSuccess -> {
                    val uri = try {
                        FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            event.file
                        )
                    } catch (_: Exception) {
                        return@collect
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = if (uiState.selectedFormat == "csv") "text/csv"
                               else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Export"))
                }
                is ExportEvent.ExportError -> { /* handled by snackbar */ }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Export Time Entries",
            style = MaterialTheme.typography.titleLarge
        )

        // Format selection
        FormatSelector(
            selectedFormat = uiState.selectedFormat,
            onFormatSelected = { viewModel.setFormat(it) }
        )

        // Date range
        DateRangePicker(
            dateFrom = uiState.dateFrom,
            dateTo = uiState.dateTo,
            onDateFromSelected = { viewModel.setDateFrom(it) },
            onDateToSelected = { viewModel.setDateTo(it) }
        )

        // Project filter
        ProjectFilter(
            projects = uiState.projects,
            selectedProject = uiState.selectedProject,
            onProjectSelected = { viewModel.setProject(it) }
        )

        // User filter (PMO only)
        if (uiState.isPmo) {
            UserFilter(
                users = uiState.users,
                selectedUser = uiState.selectedUser,
                onUserSelected = { viewModel.setUser(it) }
            )
        }

        // Error message
        if (uiState.error != null) {
            Text(
                text = uiState.error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.bodySmall
            )
        }

        // Export button
        Button(
            onClick = { viewModel.export() },
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.dateFrom != null && uiState.dateTo != null && !uiState.isExporting,
            shape = RoundedCornerShape(8.dp)
        ) {
            if (uiState.isExporting) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(end = 8.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Text("Exporting...")
            } else {
                Text("Export")
            }
        }
    }
}

@Composable
private fun FormatSelector(
    selectedFormat: String,
    onFormatSelected: (String) -> Unit
) {
    Column {
        Text(
            text = "Format",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedFormat == "csv",
                onClick = { onFormatSelected("csv") },
                label = { Text("CSV") }
            )
            FilterChip(
                selected = selectedFormat == "xlsx",
                onClick = { onFormatSelected("xlsx") },
                label = { Text("Excel") }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateRangePicker(
    dateFrom: LocalDate?,
    dateTo: LocalDate?,
    onDateFromSelected: (LocalDate) -> Unit,
    onDateToSelected: (LocalDate) -> Unit
) {
    var showDateFromPicker by remember { mutableStateOf(false) }
    var showDateToPicker by remember { mutableStateOf(false) }

    Column {
        Text(
            text = "Date Range",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = dateFrom?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("From") },
                trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Pick date") },
                modifier = Modifier
                    .weight(1f)
                    .clickable { showDateFromPicker = true },
                enabled = true,
                shape = RoundedCornerShape(8.dp)
            )
            OutlinedTextField(
                value = dateTo?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("To") },
                trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Pick date") },
                modifier = Modifier
                    .weight(1f)
                    .clickable { showDateToPicker = true },
                enabled = true,
                shape = RoundedCornerShape(8.dp)
            )
        }
    }

    // DatePicker dialogs
    if (showDateFromPicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateFrom?.atStartOfDay(ZoneId.of("UTC"))
                ?.toInstant()?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDateFromPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val d = Instant.ofEpochMilli(it)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                        onDateFromSelected(d)
                    }
                    showDateFromPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDateFromPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDateToPicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateTo?.atStartOfDay(ZoneId.of("UTC"))
                ?.toInstant()?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDateToPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val d = Instant.ofEpochMilli(it)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                        onDateToSelected(d)
                    }
                    showDateToPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDateToPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Click handlers for text fields
    // The OutlinedTextField has a Modifier.clickable that opens the DatePickerDialog.
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProjectFilter(
    projects: List<com.qizhi.pwt.data.remote.dto.ProjectResponse>,
    selectedProject: com.qizhi.pwt.data.remote.dto.ProjectResponse?,
    onProjectSelected: (com.qizhi.pwt.data.remote.dto.ProjectResponse?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(
            text = "Project (optional)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedProject?.name ?: "All Projects",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("All Projects") },
                    onClick = {
                        onProjectSelected(null)
                        expanded = false
                    }
                )
                projects.forEach { project ->
                    DropdownMenuItem(
                        text = { Text(project.name) },
                        onClick = {
                            onProjectSelected(project)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserFilter(
    users: List<com.qizhi.pwt.data.remote.dto.UserResponse>,
    selectedUser: com.qizhi.pwt.data.remote.dto.UserResponse?,
    onUserSelected: (com.qizhi.pwt.data.remote.dto.UserResponse?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(
            text = "User (optional)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedUser?.displayName ?: "All Users",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("All Users") },
                    onClick = {
                        onUserSelected(null)
                        expanded = false
                    }
                )
                users.forEach { user ->
                    DropdownMenuItem(
                        text = { Text(user.displayName) },
                        onClick = {
                            onUserSelected(user)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
