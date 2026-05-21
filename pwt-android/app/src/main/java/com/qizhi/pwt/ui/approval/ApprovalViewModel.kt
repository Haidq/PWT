package com.qizhi.pwt.ui.approval

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.remote.dto.PendingEntryGroup
import com.qizhi.pwt.data.remote.dto.PendingEntryResponse
import com.qizhi.pwt.data.repository.ApprovalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ApprovalUiState(
    val groups: List<PendingEntryGroup> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isProcessingId: Long? = null,
    val error: String? = null,
    val rejectedEntry: PendingEntryResponse? = null,
    val showRejectDialog: Boolean = false,
    val overrideTarget: PendingEntryResponse? = null,
    val showOverrideDialog: Boolean = false
)

sealed class ApprovalEvent {
    data class ShowSnackbar(val message: String) : ApprovalEvent()
    data class EntryApproved(val entryId: Long) : ApprovalEvent()
    data class EntryRejected(val entryId: Long) : ApprovalEvent()
    data class EntryOverridden(val entryId: Long) : ApprovalEvent()
}

@HiltViewModel
class ApprovalViewModel @Inject constructor(
    private val approvalRepository: ApprovalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ApprovalUiState())
    val uiState: StateFlow<ApprovalUiState> = _uiState.asStateFlow()

    private val _events = Channel<ApprovalEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadPendingEntries()
    }

    fun loadPendingEntries() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val result = approvalRepository.getPendingEntries()
            result.fold(
                onSuccess = { groups ->
                    _uiState.value = _uiState.value.copy(
                        groups = groups,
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
        }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        loadPendingEntries()
    }

    fun showRejectDialog(entry: PendingEntryResponse) {
        _uiState.value = _uiState.value.copy(
            rejectedEntry = entry,
            showRejectDialog = true
        )
    }

    fun dismissRejectDialog() {
        _uiState.value = _uiState.value.copy(
            rejectedEntry = null,
            showRejectDialog = false
        )
    }

    fun approveEntry(entryId: Long) {
        _uiState.value = _uiState.value.copy(isProcessingId = entryId)
        viewModelScope.launch {
            val result = approvalRepository.approveEntry(entryId)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isProcessingId = null)
                    removeEntryFromList(entryId)
                    _events.trySend(ApprovalEvent.EntryApproved(entryId))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isProcessingId = null)
                    _events.trySend(ApprovalEvent.ShowSnackbar(
                        error.message ?: "Connection lost. Your data is safe."
                    ))
                }
            )
        }
    }

    fun rejectEntry(entryId: Long, comment: String) {
        _uiState.value = _uiState.value.copy(isProcessingId = entryId)
        viewModelScope.launch {
            val result = approvalRepository.rejectEntry(entryId, comment)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isProcessingId = null,
                        showRejectDialog = false,
                        rejectedEntry = null
                    )
                    removeEntryFromList(entryId)
                    _events.trySend(ApprovalEvent.EntryRejected(entryId))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isProcessingId = null)
                    _events.trySend(ApprovalEvent.ShowSnackbar(
                        error.message ?: "Connection lost. Your data is safe."
                    ))
                }
            )
        }
    }

    fun showOverrideDialog(entry: PendingEntryResponse) {
        _uiState.value = _uiState.value.copy(
            overrideTarget = entry,
            showOverrideDialog = true
        )
    }

    fun dismissOverrideDialog() {
        _uiState.value = _uiState.value.copy(
            overrideTarget = null,
            showOverrideDialog = false
        )
    }

    fun overrideEntry(entryId: Long, correctedDurationMinutes: Int, correctedNote: String?, auditNote: String) {
        _uiState.value = _uiState.value.copy(isProcessingId = entryId)
        viewModelScope.launch {
            val result = approvalRepository.overrideEntry(entryId, correctedDurationMinutes, correctedNote, auditNote)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isProcessingId = null,
                        showOverrideDialog = false,
                        overrideTarget = null
                    )
                    _events.trySend(ApprovalEvent.EntryOverridden(entryId))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isProcessingId = null)
                    _events.trySend(ApprovalEvent.ShowSnackbar(
                        error.message ?: "Connection lost. Your data is safe."
                    ))
                }
            )
        }
    }

    private fun removeEntryFromList(entryId: Long) {
        val updatedGroups = _uiState.value.groups.mapNotNull { group ->
            val updatedEntries = group.entries.filter { it.id != entryId }
            if (updatedEntries.isEmpty()) null else group.copy(entries = updatedEntries)
        }
        _uiState.value = _uiState.value.copy(groups = updatedGroups)
    }
}
