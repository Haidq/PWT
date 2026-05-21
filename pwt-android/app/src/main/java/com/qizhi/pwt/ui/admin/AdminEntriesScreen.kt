package com.qizhi.pwt.ui.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qizhi.pwt.data.remote.dto.ProjectResponse
import com.qizhi.pwt.data.remote.dto.TimeEntryResponse
import com.qizhi.pwt.data.remote.dto.UserResponse
import com.qizhi.pwt.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEntriesScreen(
    onNavigateBack: () -> Unit
) {
    val viewModel: AdminEntriesViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilters by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Entries") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showFilters = !showFilters }) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filters",
                            tint = if (viewModel.hasActiveFilters()) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Filter panel
            if (showFilters) {
                FilterPanel(
                    filterOptions = uiState.filterOptions,
                    selectedProjectId = uiState.selectedProjectId,
                    selectedUserId = uiState.selectedUserId,
                    dateFrom = uiState.dateFrom,
                    dateTo = uiState.dateTo,
                    onProjectChanged = viewModel::updateProjectFilter,
                    onUserChanged = viewModel::updateUserFilter,
                    onDateFromChanged = viewModel::updateDateFrom,
                    onDateToChanged = viewModel::updateDateTo,
                    onApply = viewModel::applyFilters,
                    onClear = viewModel::clearFilters
                )
            }

            // Active filter chips
            if (viewModel.hasActiveFilters()) {
                ActiveFilterChips(
                    selectedProjectName = uiState.filterOptions.projects
                        .find { it.id == uiState.selectedProjectId }?.name,
                    selectedUserName = uiState.filterOptions.users
                        .find { it.id == uiState.selectedUserId }?.displayName,
                    dateFrom = uiState.dateFrom,
                    dateTo = uiState.dateTo,
                    onClearProject = { viewModel.updateProjectFilter(null); viewModel.applyFilters() },
                    onClearUser = { viewModel.updateUserFilter(null); viewModel.applyFilters() },
                    onClearDateFrom = { viewModel.updateDateFrom(null); viewModel.applyFilters() },
                    onClearDateTo = { viewModel.updateDateTo(null); viewModel.applyFilters() },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // Content
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(uiState.error ?: "Error", color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadEntries() }) {
                                Text("Retry")
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item { Spacer(modifier = Modifier.height(4.dp)) }

                        if (uiState.entries.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No entries found",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(uiState.entries) { entry ->
                                EntryCard(entry = entry)
                            }
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPanel(
    filterOptions: FilterOptions,
    selectedProjectId: Long?,
    selectedUserId: Long?,
    dateFrom: String?,
    dateTo: String?,
    onProjectChanged: (Long?) -> Unit,
    onUserChanged: (Long?) -> Unit,
    onDateFromChanged: (String?) -> Unit,
    onDateToChanged: (String?) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit
) {
    Surface(
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Filters",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Project selector
            var projectExpanded by remember { mutableStateOf(false) }
            val selectedProjectName = filterOptions.projects
                .find { it.id == selectedProjectId }?.name ?: ""

            ExposedDropdownMenuBox(
                expanded = projectExpanded,
                onExpandedChange = { projectExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedProjectName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Project") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = projectExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    singleLine = true
                )
                ExposedDropdownMenu(
                    expanded = projectExpanded,
                    onDismissRequest = { projectExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All Projects") },
                        onClick = { onProjectChanged(null); projectExpanded = false }
                    )
                    filterOptions.projects.forEach { project ->
                        DropdownMenuItem(
                            text = { Text(project.name) },
                            onClick = { onProjectChanged(project.id); projectExpanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // User selector
            var userExpanded by remember { mutableStateOf(false) }
            val selectedUserName = filterOptions.users
                .find { it.id == selectedUserId }?.displayName ?: ""

            ExposedDropdownMenuBox(
                expanded = userExpanded,
                onExpandedChange = { userExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedUserName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("User") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = userExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    singleLine = true
                )
                ExposedDropdownMenu(
                    expanded = userExpanded,
                    onDismissRequest = { userExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All Users") },
                        onClick = { onUserChanged(null); userExpanded = false }
                    )
                    filterOptions.users.forEach { user ->
                        DropdownMenuItem(
                            text = { Text(user.displayName) },
                            onClick = { onUserChanged(user.id); userExpanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Date range
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dateFrom ?: "",
                    onValueChange = { onDateFromChanged(it.ifBlank { null }) },
                    label = { Text("Date From") },
                    placeholder = { Text("YYYY-MM-DD") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = dateTo ?: "",
                    onValueChange = { onDateToChanged(it.ifBlank { null }) },
                    label = { Text("Date To") },
                    placeholder = { Text("YYYY-MM-DD") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f)) {
                    Text("Clear")
                }
                Button(onClick = onApply, modifier = Modifier.weight(1f)) {
                    Text("Apply")
                }
            }
        }
    }
}

@Composable
private fun ActiveFilterChips(
    selectedProjectName: String?,
    selectedUserName: String?,
    dateFrom: String?,
    dateTo: String?,
    onClearProject: () -> Unit,
    onClearUser: () -> Unit,
    onClearDateFrom: () -> Unit,
    onClearDateTo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (selectedProjectName != null) {
            FilterChip(
                selected = true,
                onClick = onClearProject,
                label = { Text(selectedProjectName, style = MaterialTheme.typography.labelSmall) },
                trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) }
            )
        }
        if (selectedUserName != null) {
            FilterChip(
                selected = true,
                onClick = onClearUser,
                label = { Text(selectedUserName, style = MaterialTheme.typography.labelSmall) },
                trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) }
            )
        }
        if (dateFrom != null) {
            FilterChip(
                selected = true,
                onClick = onClearDateFrom,
                label = { Text("From: $dateFrom", style = MaterialTheme.typography.labelSmall) },
                trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) }
            )
        }
        if (dateTo != null) {
            FilterChip(
                selected = true,
                onClick = onClearDateTo,
                label = { Text("To: $dateTo", style = MaterialTheme.typography.labelSmall) },
                trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) }
            )
        }
    }
}

@Composable
private fun EntryCard(entry: TimeEntryResponse) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = entry.projectName ?: "Unknown Project",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = entry.userName ?: "Unknown User",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${entry.durationMinutes ?: 0} min",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (entry.entryDate.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = entry.entryDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = entry.status,
                        style = MaterialTheme.typography.bodySmall,
                        color = when (entry.status) {
                            "APPROVED" -> MaterialTheme.colorScheme.primary
                            "REJECTED" -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            if (!entry.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

data class FilterOptions(
    val projects: List<ProjectResponse> = emptyList(),
    val users: List<UserResponse> = emptyList(),
    val isLoading: Boolean = false
)

data class AdminEntriesUiState(
    val entries: List<TimeEntryResponse> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val filterOptions: FilterOptions = FilterOptions(),
    val selectedProjectId: Long? = null,
    val selectedUserId: Long? = null,
    val dateFrom: String? = null,
    val dateTo: String? = null
)

@HiltViewModel
class AdminEntriesViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminEntriesUiState())
    val uiState: StateFlow<AdminEntriesUiState> = _uiState.asStateFlow()

    init {
        loadFilterOptions()
        loadEntries()
    }

    fun hasActiveFilters(): Boolean {
        val s = _uiState.value
        return s.selectedProjectId != null || s.selectedUserId != null
                || s.dateFrom != null || s.dateTo != null
    }

    fun loadEntries() {
        val s = _uiState.value
        _uiState.value = s.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val result = adminRepository.getAdminEntries(
                projectId = s.selectedProjectId,
                userId = s.selectedUserId,
                dateFrom = s.dateFrom,
                dateTo = s.dateTo
            )
            result.fold(
                onSuccess = { entries ->
                    _uiState.value = _uiState.value.copy(entries = entries, isLoading = false)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        error = error.message ?: "Failed to load entries",
                        isLoading = false
                    )
                }
            )
        }
    }

    fun loadFilterOptions() {
        viewModelScope.launch {
            val projectsResult = adminRepository.getAdminProjects()
            val usersResult = adminRepository.getAdminUsers()
            val projects = projectsResult.getOrNull() ?: emptyList()
            val users = usersResult.getOrNull() ?: emptyList()
            _uiState.value = _uiState.value.copy(
                filterOptions = FilterOptions(projects = projects, users = users)
            )
        }
    }

    fun updateProjectFilter(projectId: Long?) {
        _uiState.value = _uiState.value.copy(selectedProjectId = projectId)
    }

    fun updateUserFilter(userId: Long?) {
        _uiState.value = _uiState.value.copy(selectedUserId = userId)
    }

    fun updateDateFrom(date: String?) {
        _uiState.value = _uiState.value.copy(dateFrom = date)
    }

    fun updateDateTo(date: String?) {
        _uiState.value = _uiState.value.copy(dateTo = date)
    }

    fun applyFilters() {
        loadEntries()
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            selectedProjectId = null,
            selectedUserId = null,
            dateFrom = null,
            dateTo = null
        )
        loadEntries()
    }
}
