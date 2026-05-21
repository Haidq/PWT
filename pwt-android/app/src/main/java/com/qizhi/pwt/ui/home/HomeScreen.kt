package com.qizhi.pwt.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.remote.dto.TimeEntryResponse
import com.qizhi.pwt.data.remote.dto.UserProjectResponse
import com.qizhi.pwt.data.repository.ProjectMemberRepository
import com.qizhi.pwt.data.repository.TimeEntryRepository
import com.qizhi.pwt.ui.theme.StatusPending
import com.qizhi.pwt.ui.theme.StatusApproved
import com.qizhi.pwt.ui.theme.StatusRejected
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onNavigateToAdmin: () -> Unit = {},
    onNavigateToProjects: () -> Unit = {},
    onNavigateToProjectDetail: (Long, String) -> Unit = { _, _ -> },
    onNavigateToTimeEntry: () -> Unit = {},
    onNavigateToApprovals: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToExport: () -> Unit = {},
    onNavigateToHolidays: () -> Unit = {},
    onNavigateToAdminDashboard: () -> Unit = {},
    isAdmin: Boolean = false,
    isPmo: Boolean = false,
    isPm: Boolean = false,
    isTeamMember: Boolean = false,
    refreshKey: Int = 0,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(isTeamMember, refreshKey) {
        if (isTeamMember) {
            viewModel.loadMyProjects()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.ShowSnackbar -> {
                    // Snackbar handling (simplified — could use SnackbarHost)
                }
            }
        }
    }

    // Resubmit dialog
    if (uiState.showResubmitDialog && uiState.resubmitTarget != null) {
        ResubmitDialog(
            entry = uiState.resubmitTarget!!,
            isProcessing = uiState.isResubmittingId != null,
            onDismiss = { viewModel.dismissResubmitDialog() },
            onResubmit = { durationMinutes, note ->
                viewModel.resubmitEntry(uiState.resubmitTarget!!.id, durationMinutes, note)
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (isTeamMember) {
            TeamMemberHomeContent(
                uiState = uiState,
                onRefresh = { viewModel.loadMyProjects() },
                onProjectClick = onNavigateToProjectDetail,
                onNavigateToTimeEntry = onNavigateToTimeEntry,
                onLogout = onLogout,
                onResubmitClick = { viewModel.showResubmitDialog(it) }
            )
        } else {
            PmoAdminHomeContent(
                onLogout = onLogout,
                onNavigateToAdmin = onNavigateToAdmin,
                onNavigateToProjects = onNavigateToProjects,
                onNavigateToApprovals = onNavigateToApprovals,
                onNavigateToDashboard = onNavigateToDashboard,
                onNavigateToExport = onNavigateToExport,
                onNavigateToHolidays = onNavigateToHolidays,
                onNavigateToAdminDashboard = onNavigateToAdminDashboard,
                isAdmin = isAdmin,
                isPmo = isPmo || isPm
            )
        }
    }
}

@Composable
private fun TeamMemberHomeContent(
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    onProjectClick: (Long, String) -> Unit,
    onNavigateToTimeEntry: () -> Unit,
    onLogout: () -> Unit,
    onResubmitClick: (TimeEntryResponse) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "My Projects",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(16.dp))

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null && uiState.projects.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.error ?: "Unknown error",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedButton(onClick = onRefresh) {
                            Text("Retry")
                        }
                    }
                }
            }
            else -> {
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        if (uiState.projects.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(32.dp),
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
                            items(uiState.projects, key = { it.id }) { project ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onProjectClick(project.id, project.name) },
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Text(
                                            text = project.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = project.code,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Today's Entries Section
                        item {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Today's Entries",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        if (uiState.todayEntries.isEmpty()) {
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
                            items(uiState.todayEntries, key = { it.id }) { entry ->
                                HomeEntryCard(
                                    entry = entry,
                                    onResubmitClick = if (entry.status == "REJECTED") onResubmitClick else null
                                )
                            }
                        }

                        // Log Time button
                        item {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = onNavigateToTimeEntry,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Log Time")
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Logout")
        }
    }
}

@Composable
private fun HomeEntryCard(
    entry: TimeEntryResponse,
    onResubmitClick: ((TimeEntryResponse) -> Unit)? = null
) {
    val statusColor = when (entry.status) {
        "APPROVED" -> StatusApproved
        "REJECTED" -> StatusRejected
        else -> StatusPending
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(if (onResubmitClick != null) 96.dp else 72.dp)
                        .align(Alignment.CenterStart)
                        .background(statusColor)
                        .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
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
                        if (onResubmitClick != null && entry.rejectionReason != null) {
                            Text(
                                text = "Rejected: ${entry.rejectionReason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusRejected,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        if (onResubmitClick != null && entry.rejectedByPmName != null) {
                            Text(
                                text = "by ${entry.rejectedByPmName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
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
            if (onResubmitClick != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ) {
                    TextButton(
                        onClick = { onResubmitClick(entry) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Edit & Resubmit", color = StatusRejected)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResubmitDialog(
    entry: TimeEntryResponse,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onResubmit: (durationMinutes: Int, note: String?) -> Unit
) {
    var hours by remember { mutableStateOf((entry.durationMinutes / 60.0).toString()) }
    var note by remember { mutableStateOf(entry.note ?: "") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit & Resubmit") },
        text = {
            Column {
                if (entry.rejectionReason != null) {
                    Text(
                        text = "Rejection: ${entry.rejectionReason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusRejected
                    )
                    Spacer(Modifier.height(12.dp))
                }
                androidx.compose.material3.OutlinedTextField(
                    value = hours,
                    onValueChange = { hours = it },
                    label = { Text("Hours") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val h = hours.toDoubleOrNull() ?: return@TextButton
                    if (h > 0) {
                        onResubmit((h * 60).roundToInt(), note.ifBlank { null })
                    }
                },
                enabled = !isProcessing
            ) {
                Text(if (isProcessing) "Submitting..." else "Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun PmoAdminHomeContent(
    onLogout: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToProjects: () -> Unit,
    onNavigateToApprovals: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToExport: () -> Unit = {},
    onNavigateToHolidays: () -> Unit = {},
    onNavigateToAdminDashboard: () -> Unit = {},
    isAdmin: Boolean,
    isPmo: Boolean
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome to PWT",
                style = MaterialTheme.typography.headlineMedium
            )

            if (isPmo || isAdmin) {
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onNavigateToDashboard,
                    modifier = Modifier.widthIn(min = 200.dp)
                ) {
                    Text("Dashboard")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onNavigateToApprovals,
                    modifier = Modifier.widthIn(min = 200.dp)
                ) {
                    Text("Approvals")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onNavigateToExport,
                    modifier = Modifier.widthIn(min = 200.dp)
                ) {
                    Text("Export")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onNavigateToProjects,
                    modifier = Modifier.widthIn(min = 200.dp)
                ) {
                    Text("Project Management")
                }
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onNavigateToAdminDashboard,
                    modifier = Modifier.widthIn(min = 200.dp)
                ) {
                    Text("Admin Dashboard")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onNavigateToAdmin,
                    modifier = Modifier.widthIn(min = 200.dp)
                ) {
                    Text("User Management")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onNavigateToHolidays,
                    modifier = Modifier.widthIn(min = 200.dp)
                ) {
                    Text("Holiday Calendar")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedButton(
                onClick = onLogout,
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Logout")
            }
        }
    }
}

data class HomeUiState(
    val projects: List<UserProjectResponse> = emptyList(),
    val todayEntries: List<TimeEntryResponse> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val rejectedEntries: List<TimeEntryResponse> = emptyList(),
    val isResubmittingId: Long? = null,
    val resubmitTarget: TimeEntryResponse? = null,
    val showResubmitDialog: Boolean = false
)

sealed class HomeEvent {
    data class ShowSnackbar(val message: String) : HomeEvent()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val projectMemberRepository: ProjectMemberRepository,
    private val timeEntryRepository: TimeEntryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun loadMyProjects() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val projectsDeferred = async { projectMemberRepository.getMyProjects() }
            val entriesDeferred = async { timeEntryRepository.getTimeEntries(todayStr) }
            val rejectedDeferred = async { timeEntryRepository.getRejectedEntries() }

            val projectsResult = projectsDeferred.await()
            val entriesResult = entriesDeferred.await()
            val rejectedResult = rejectedDeferred.await()

            projectsResult.fold(
                onSuccess = { projects ->
                    _uiState.value = _uiState.value.copy(
                        projects = projects,
                        isLoading = false,
                        isRefreshing = false,
                        error = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = error.message
                    )
                }
            )

            entriesResult.fold(
                onSuccess = { entries ->
                    _uiState.value = _uiState.value.copy(todayEntries = entries)
                },
                onFailure = { /* entries are supplementary */ }
            )

            rejectedResult.fold(
                onSuccess = { rejected ->
                    _uiState.value = _uiState.value.copy(rejectedEntries = rejected)
                },
                onFailure = { /* rejected entries are supplementary */ }
            )
        }
    }

    fun showResubmitDialog(entry: TimeEntryResponse) {
        _uiState.value = _uiState.value.copy(
            resubmitTarget = entry,
            showResubmitDialog = true
        )
    }

    fun dismissResubmitDialog() {
        _uiState.value = _uiState.value.copy(
            resubmitTarget = null,
            showResubmitDialog = false
        )
    }

    fun resubmitEntry(entryId: Long, durationMinutes: Int, note: String?) {
        _uiState.value = _uiState.value.copy(isResubmittingId = entryId)
        viewModelScope.launch {
            val result = timeEntryRepository.updateTimeEntry(entryId, durationMinutes, note)
            result.fold(
                onSuccess = {
                    val resubmitResult = timeEntryRepository.resubmitEntry(entryId)
                    resubmitResult.fold(
                        onSuccess = {
                            _uiState.value = _uiState.value.copy(
                                isResubmittingId = null,
                                showResubmitDialog = false,
                                resubmitTarget = null
                            )
                            _events.trySend(HomeEvent.ShowSnackbar("Entry resubmitted for approval"))
                            loadMyProjects()
                        },
                        onFailure = { error ->
                            _uiState.value = _uiState.value.copy(isResubmittingId = null)
                            _events.trySend(HomeEvent.ShowSnackbar(
                                error.message ?: "Connection lost. Your data is safe."
                            ))
                        }
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isResubmittingId = null)
                    _events.trySend(HomeEvent.ShowSnackbar(
                        error.message ?: "Connection lost. Your data is safe."
                    ))
                }
            )
        }
    }
}
