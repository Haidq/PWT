package com.qizhi.pwt.ui.approval

import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.hilt.navigation.compose.hiltViewModel
import com.qizhi.pwt.data.remote.dto.PendingEntryGroup
import com.qizhi.pwt.data.remote.dto.PendingEntryResponse
import com.qizhi.pwt.ui.theme.StatusApproved
import com.qizhi.pwt.ui.theme.StatusPending
import com.qizhi.pwt.ui.theme.StatusRejected



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApprovalListScreen(
    onNavigateBack: () -> Unit,
    viewModel: ApprovalViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Collect events
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ApprovalEvent.ShowSnackbar -> {
                    val isError = event.message.contains("error", true) ||
                            event.message.contains("fail", true) ||
                            event.message.contains("lost", true) ||
                            event.message.contains("denied", true) ||
                            event.message.contains("already", true)
                    if (isError) {
                        snackbarHostState.showSnackbar(event.message)
                    } else {
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
                is ApprovalEvent.EntryApproved -> {
                    snackbarHostState.showSnackbar("Entry approved")
                }
                is ApprovalEvent.EntryRejected -> {
                    snackbarHostState.showSnackbar("Entry rejected")
                }
                is ApprovalEvent.EntryOverridden -> {
                    snackbarHostState.showSnackbar("Entry overridden successfully")
                }
            }
        }
    }

    // Override dialog
    if (uiState.showOverrideDialog && uiState.overrideTarget != null) {
        OverrideDialog(
            entry = uiState.overrideTarget!!,
            isProcessing = uiState.isProcessingId == uiState.overrideTarget!!.id,
            onConfirm = { durationMinutes, note, auditNote ->
                viewModel.overrideEntry(uiState.overrideTarget!!.id, durationMinutes, note, auditNote)
            },
            onDismiss = { viewModel.dismissOverrideDialog() }
        )
    }

    // Rejection dialog
    if (uiState.showRejectDialog && uiState.rejectedEntry != null) {
        RejectionDialog(
            entry = uiState.rejectedEntry!!,
            isProcessing = uiState.isProcessingId == uiState.rejectedEntry!!.id,
            onConfirm = { comment ->
                viewModel.rejectEntry(uiState.rejectedEntry!!.id, comment)
            },
            onDismiss = { viewModel.dismissRejectDialog() }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pending Approvals") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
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
                uiState.error != null && uiState.groups.isEmpty() -> {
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
                        OutlinedButton(onClick = { viewModel.loadPendingEntries() }) {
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
                        if (uiState.groups.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "✅",
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    Text(
                                        text = "All caught up!",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "No pending approvals.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(uiState.groups, key = { it.userId }) { group ->
                                    GroupSection(
                                        group = group,
                                        isProcessingId = uiState.isProcessingId,
                                        onApprove = { viewModel.approveEntry(it) },
                                        onReject = { viewModel.showRejectDialog(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupSection(
    group: PendingEntryGroup,
    isProcessingId: Long?,
    onApprove: (Long) -> Unit,
    onReject: (PendingEntryResponse) -> Unit
) {
    Column {
        Text(
            text = group.userDisplayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(vertical = 4.dp)
        )
        Spacer(Modifier.height(4.dp))

        group.entries.forEach { entry ->
            ApprovalCard(
                entry = entry,
                isProcessing = isProcessingId == entry.id,
                onApprove = { onApprove(entry.id) },
                onReject = { onReject(entry) }
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun ApprovalCard(
    entry: PendingEntryResponse,
    isProcessing: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val statusColor = when (entry.status) {
        "APPROVED" -> StatusApproved
        "REJECTED" -> StatusRejected
        else -> StatusPending
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp)
        ) {
            // Left-border accent + content
            Box(modifier = Modifier.fillMaxWidth()) {
                // Left border
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(100.dp)
                        .align(Alignment.CenterStart)
                        .background(statusColor)
                        .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
                ) {
                    // Project name and status chip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = entry.projectName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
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

                    Spacer(Modifier.height(4.dp))

                    // Date and hours
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = entry.entryDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "${entry.durationMinutes / 60}h ${entry.durationMinutes % 60}m",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Note
                    if (!entry.note.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = entry.note ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Approve / Reject buttons
                    if (entry.status == "PENDING") {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onReject,
                                modifier = Modifier.weight(1f),
                                enabled = !isProcessing,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = StatusRejected
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Reject")
                            }
                            Button(
                                onClick = onApprove,
                                modifier = Modifier.weight(1f),
                                enabled = !isProcessing,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                if (isProcessing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text("Approve")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RejectionDialog(
    entry: PendingEntryResponse,
    isProcessing: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        title = {
            Text("Reject Entry")
        },
        text = {
            Column {
                Text(
                    text = "${entry.projectName} - ${entry.entryDate}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${entry.durationMinutes / 60}h ${entry.durationMinutes % 60}m" +
                            if (!entry.note.isNullOrBlank()) " · ${entry.note}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Reason for rejection *") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isProcessing
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(comment) },
                enabled = comment.isNotBlank() && !isProcessing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusRejected
                )
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Submit Rejection")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isProcessing
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun OverrideDialog(
    entry: PendingEntryResponse,
    isProcessing: Boolean,
    onConfirm: (durationMinutes: Int, note: String?, auditNote: String) -> Unit,
    onDismiss: () -> Unit
) {
    var correctedHours by remember { mutableStateOf((entry.durationMinutes / 60.0).toString()) }
    var correctedNote by remember { mutableStateOf(entry.note ?: "") }
    var auditNote by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        title = {
            Text("Override Entry")
        },
        text = {
            Column {
                Text(
                    text = "${entry.projectName} - ${entry.entryDate}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Current: ${entry.durationMinutes / 60}h ${entry.durationMinutes % 60}m" +
                            if (!entry.note.isNullOrBlank()) " · ${entry.note}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = correctedHours,
                    onValueChange = { correctedHours = it },
                    label = { Text("Corrected Hours") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = correctedNote,
                    onValueChange = { correctedNote = it },
                    label = { Text("Corrected Note (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = auditNote,
                    onValueChange = { auditNote = it },
                    label = { Text("Audit Note *") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = correctedHours.toDoubleOrNull() ?: return@Button
                    if (h > 0) {
                        onConfirm(
                            (h * 60).roundToInt(),
                            correctedNote.ifBlank { null },
                            auditNote
                        )
                    }
                },
                enabled = auditNote.isNotBlank() && !isProcessing
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Submit Override")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isProcessing
            ) {
                Text("Cancel")
            }
        }
    )
}
