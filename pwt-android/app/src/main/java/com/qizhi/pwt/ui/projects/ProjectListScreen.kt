package com.qizhi.pwt.ui.projects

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.qizhi.pwt.data.remote.dto.ProjectRequest
import com.qizhi.pwt.data.remote.dto.ProjectResponse
import com.qizhi.pwt.data.remote.dto.UserResponse
import com.qizhi.pwt.ui.theme.StatusApproved
import com.qizhi.pwt.ui.theme.StatusPending

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ProjectEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                    viewModel.clearEvent()
                }
                is ProjectEvent.ProjectCreated -> {
                    snackbarHostState.showSnackbar("Project \"${event.projectName}\" created. Assign PM now?")
                    viewModel.clearEvent()
                }
                is ProjectEvent.ProjectDeactivated -> {
                    snackbarHostState.showSnackbar("Project \"${event.projectName}\" deactivated")
                    viewModel.clearEvent()
                }
                is ProjectEvent.PmAssigned -> {
                    snackbarHostState.showSnackbar("${event.pmName} assigned as PM for ${event.projectName}")
                    viewModel.clearEvent()
                }
                null -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Project Management") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showCreateForm() }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Project")
                Spacer(Modifier.width(8.dp))
                Text("Create Project")
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && uiState.projects.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.error != null && uiState.projects.isEmpty() -> {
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
                        OutlinedButton(onClick = { viewModel.loadProjects() }) {
                            Text("Retry")
                        }
                    }
                }
                else -> {
                    PullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = { viewModel.refresh() },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (uiState.projects.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No projects found",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 16.dp,
                                    vertical = 8.dp
                                )
                            ) {
                                items(uiState.projects, key = { it.id }) { project ->
                                    ProjectCard(
                                        project = project,
                                        onEdit = { viewModel.showEditForm(project) },
                                        onAssignPm = { viewModel.showAssignPmDialog(project) },
                                        onDeactivate = { viewModel.showDeactivateDialog(project) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Create form dialog
    if (uiState.showCreateForm) {
        ProjectFormDialog(
            project = null,
            isSaving = uiState.isSaving,
            codeAvailable = uiState.codeAvailable,
            codeChecking = uiState.codeChecking,
            onCodeChanged = { viewModel.checkCodeDebounced(it) },
            onSave = { request -> viewModel.createProject(request) },
            onDismiss = { viewModel.dismissForm() }
        )
    }

    // Edit form dialog
    if (uiState.showEditForm && uiState.editingProject != null) {
        val editingProject = uiState.editingProject!!
        ProjectFormDialog(
            project = editingProject,
            isSaving = uiState.isSaving,
            codeAvailable = null,
            codeChecking = false,
            onCodeChanged = {},
            onSave = { request -> viewModel.updateProject(editingProject.id, request) },
            onDismiss = { viewModel.dismissForm() }
        )
    }

    // Assign PM dialog
    if (uiState.showAssignPmDialog && uiState.projectToAssignPm != null) {
        val projectToAssignPm = uiState.projectToAssignPm!!
        AssignPmDialog(
            project = projectToAssignPm,
            availablePms = uiState.availablePms,
            isSaving = uiState.isSaving,
            onAssign = { pmUserId -> viewModel.assignPm(projectToAssignPm.id, pmUserId) },
            onDismiss = { viewModel.dismissAssignPmDialog() }
        )
    }

    // Deactivate confirmation dialog
    if (uiState.projectToDeactivate != null) {
        DeactivateProjectConfirmDialog(
            projectName = uiState.projectToDeactivate!!.name,
            isSaving = uiState.isSaving,
            onConfirm = { viewModel.deactivateProject() },
            onDismiss = { viewModel.dismissDeactivateDialog() }
        )
    }
}

@Composable
private fun ProjectCard(
    project: ProjectResponse,
    onEdit: () -> Unit,
    onAssignPm: () -> Unit,
    onDeactivate: () -> Unit
) {
    val isActive = project.status == "active"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleSmall,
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
                }

                StatusChip(isActive = isActive)
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = project.pmName ?: "No PM assigned",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (project.pmName != null)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (isActive && project.pmUserId == null) {
                    TextButton(onClick = onAssignPm) {
                        Text("Assign PM", style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (isActive) {
                    IconButton(onClick = onDeactivate, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Deactivate project",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(isActive: Boolean) {
    val colorPair = if (isActive) {
        StatusApproved.copy(alpha = 0.2f) to Color(0xFF1B5E20)
    } else {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f) to
                MaterialTheme.colorScheme.onErrorContainer
    }
    val (bgColor, textColor) = colorPair
    val label = if (isActive) "Active" else "Inactive"

    Surface(
        shape = RoundedCornerShape(4.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = textColor
        )
    }
}

@Composable
private fun ProjectFormDialog(
    project: ProjectResponse?,
    isSaving: Boolean,
    codeAvailable: Boolean?,
    codeChecking: Boolean,
    onCodeChanged: (String) -> Unit,
    onSave: (ProjectRequest) -> Unit,
    onDismiss: () -> Unit
) {
    val isEdit = project != null
    var name by remember { mutableStateOf(project?.name ?: "") }
    var code by remember { mutableStateOf(project?.code ?: "") }
    var description by remember { mutableStateOf(project?.description ?: "") }

    val codeError = if (!isEdit && code.isNotBlank() && codeChecking) {
        "Checking..."
    } else if (!isEdit && codeAvailable == false) {
        "Code already exists"
    } else {
        null
    }
    val canSave = name.isNotBlank() && code.isNotBlank() && (isEdit || codeAvailable != false)

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(text = if (isEdit) "Edit Project" else "Create Project")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Project Name") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        code = it
                        onCodeChanged(it)
                    },
                    label = { Text("Project Code") },
                    singleLine = true,
                    enabled = !isEdit && !isSaving,
                    isError = codeError != null,
                    supportingText = codeError?.let { { Text(it, fontSize = 12.sp) } },
                    modifier = Modifier.fillMaxWidth()
                )
                if (codeChecking && code.isNotBlank()) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 1.dp
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        ProjectRequest(
                            name = name,
                            code = code,
                            description = description.ifBlank { null }
                        )
                    )
                },
                enabled = canSave && !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (isEdit) "Save" else "Create")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AssignPmDialog(
    project: ProjectResponse,
    availablePms: List<UserResponse>,
    isSaving: Boolean,
    onAssign: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedPm by remember { mutableStateOf<UserResponse?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredPms = if (searchQuery.isBlank()) availablePms
    else availablePms.filter {
        it.displayName.contains(searchQuery, ignoreCase = true) ||
                it.username.contains(searchQuery, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("Assign PM for ${project.name}") },
        text = {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search PMs") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                if (filteredPms.isEmpty()) {
                    Text(
                        text = "No PMs available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredPms, key = { it.id }) { user ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isSaving) {
                                        selectedPm = if (selectedPm?.id == user.id) null else user
                                    },
                                color = if (selectedPm?.id == user.id)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = user.displayName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "@${user.username} · ${user.role}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selectedPm?.let { onAssign(it.id) } },
                enabled = selectedPm != null && !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text("Assign")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DeactivateProjectConfirmDialog(
    projectName: String,
    isSaving: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("Deactivate Project") },
        text = {
            Text(
                "Are you sure you want to deactivate \"$projectName\"? " +
                        "The project data will be preserved but marked as inactive."
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !isSaving,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text("Deactivate")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Cancel")
            }
        }
    )
}
