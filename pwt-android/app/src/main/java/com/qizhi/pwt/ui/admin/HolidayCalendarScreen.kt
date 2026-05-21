package com.qizhi.pwt.ui.admin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qizhi.pwt.data.remote.dto.HolidayResponse
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidayCalendarScreen(
    onNavigateBack: () -> Unit,
    viewModel: HolidayViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HolidayEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                    showBottomSheet = false // close sheet after server responds
                }
            }
        }
    }

    val datePickerState = rememberDatePickerState()

    // Find holiday for selected date
    val selectedHoliday = datePickerState.selectedDateMillis?.let { millis ->
        val selected = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        uiState.holidays.find { it.date == selected.toString() }
    }

    var showBottomSheet by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<HolidayResponse?>(null) }

    // Launch bottom sheet when a date is selected
    LaunchedEffect(datePickerState.selectedDateMillis) {
        if (datePickerState.selectedDateMillis != null) {
            showBottomSheet = true
        }
    }

    // Reload holidays when displayed month/year changes (AC 13)
    LaunchedEffect(datePickerState) {
        snapshotFlow { datePickerState.displayedMonthMillis }
            .collect { millis ->
                millis?.let {
                    val year = Instant.ofEpochMilli(it)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .year
                    viewModel.setYear(year)
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Holiday Calendar") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))

                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false,
                        title = null,
                        headline = null,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Holiday key/legend
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        HolidayLegendItem(color = Color(0xFF1976D2), label = "Public")
                        Spacer(modifier = Modifier.width(24.dp))
                        HolidayLegendItem(color = Color(0xFF388E3C), label = "Company")
                    }
                }

                // Holiday list for selected month
                if (uiState.holidays.isNotEmpty()) {
                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = "Holidays (${uiState.selectedYear})",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }

                    val sorted = uiState.holidays.sortedBy { it.date }
                    items(sorted.size) { index ->
                        val holiday = sorted[index]
                        HolidayListItem(holiday = holiday)
                    }
                } else {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No holidays set for ${uiState.selectedYear}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    // Bottom sheet for add/edit holiday
    if (showBottomSheet && datePickerState.selectedDateMillis != null) {
        val selectedDate = Instant.ofEpochMilli(datePickerState.selectedDateMillis!!)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        HolidayBottomSheet(
            selectedDate = selectedDate,
            existingHoliday = selectedHoliday,
            isSaving = uiState.isSaving,
            onSave = { name, type ->
                if (selectedHoliday != null) {
                    viewModel.updateHoliday(
                        id = selectedHoliday.id,
                        date = selectedDate.toString(),
                        name = name,
                        type = type
                    )
                } else {
                    viewModel.createHoliday(
                        date = selectedDate.toString(),
                        name = name,
                        type = type
                    )
                }
                // Sheet closes when snackbar event fires (in event collector above)
            },
            onDelete = {
                if (selectedHoliday != null) {
                    confirmDelete = selectedHoliday
                }
            },
            onDismiss = {
                showBottomSheet = false
                datePickerState.selectedDateMillis = null
            }
        )
    }

    // Delete confirmation dialog
    confirmDelete?.let { holiday ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Delete Holiday") },
            text = { Text("Are you sure you want to delete \"${holiday.name}\" (${holiday.date})?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteHoliday(holiday.id)
                        confirmDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun HolidayLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(12.dp)) {
            drawCircle(color = color)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun HolidayListItem(holiday: HolidayResponse) {
    val dotColor = if (holiday.type == "PUBLIC") Color(0xFF1976D2) else Color(0xFF388E3C)
    val formatter = remember { DateTimeFormatter.ofPattern("MMM dd, yyyy") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(10.dp)) {
            drawCircle(color = dotColor)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = holiday.name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = holiday.date,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(4.dp))
        Surface(
            color = if (holiday.type == "PUBLIC") Color(0xFF1976D2).copy(alpha = 0.15f)
                    else Color(0xFF388E3C).copy(alpha = 0.15f),
            shape = MaterialTheme.shapes.extraSmall
        ) {
            Text(
                text = if (holiday.type == "PUBLIC") "Public" else "Company",
                style = MaterialTheme.typography.labelSmall,
                color = if (holiday.type == "PUBLIC") Color(0xFF1976D2) else Color(0xFF388E3C),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HolidayBottomSheet(
    selectedDate: LocalDate,
    existingHoliday: HolidayResponse?,
    isSaving: Boolean,
    onSave: (name: String, type: String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existingHoliday?.name ?: "") }
    var type by remember { mutableStateOf(existingHoliday?.type ?: "PUBLIC") }
    var typeExpanded by remember { mutableStateOf(false) }
    val isEdit = existingHoliday != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = if (isEdit) "Edit Holiday" else "Add Holiday",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Holiday Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = it }
            ) {
                OutlinedTextField(
                    value = if (type == "PUBLIC") "Public" else "Company",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Public") },
                        onClick = { type = "PUBLIC"; typeExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Company") },
                        onClick = { type = "COMPANY"; typeExpanded = false }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isEdit) {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.weight(1f),
                        enabled = !isSaving
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete")
                    }
                }

                Button(
                    onClick = { onSave(name, type) },
                    modifier = Modifier.weight(1f),
                    enabled = name.isNotBlank() && !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEdit) "Save" else "Add")
                    }
                }
            }
        }
    }
}
