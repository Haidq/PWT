package com.qizhi.pwt.ui.entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.remote.dto.TimeEntryResponse
import com.qizhi.pwt.data.remote.dto.UserProjectResponse
import com.qizhi.pwt.data.repository.ProjectMemberRepository
import com.qizhi.pwt.data.repository.TimeEntryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class TimeEntryUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val assignedProjects: List<UserProjectResponse> = emptyList(),
    val todayEntries: List<TimeEntryResponse> = emptyList(),
    val selectedProjectId: Long? = null,
    val hours: String = "",
    val note: String = "",
    val entryDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val editingEntryId: Long? = null
)

sealed class TimeEntryEvent {
    data class ShowSnackbar(val message: String) : TimeEntryEvent()
    data object EntrySubmitted : TimeEntryEvent()
}

@HiltViewModel
class TimeEntryViewModel @Inject constructor(
    private val timeEntryRepository: TimeEntryRepository,
    private val projectMemberRepository: ProjectMemberRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimeEntryUiState())
    val uiState: StateFlow<TimeEntryUiState> = _uiState.asStateFlow()

    private val _events = Channel<TimeEntryEvent>(Channel.BUFFERED)
    val events: Flow<TimeEntryEvent> = _events.receiveAsFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val projectsDeferred = async { projectMemberRepository.getMyProjects() }
            val entriesDeferred = async { timeEntryRepository.getTimeEntries(_uiState.value.entryDate) }

            val projectsResult = projectsDeferred.await()
            val entriesResult = entriesDeferred.await()

            projectsResult.fold(
                onSuccess = { projects ->
                    _uiState.value = _uiState.value.copy(
                        assignedProjects = projects,
                        isLoading = false,
                        error = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
            )

            entriesResult.fold(
                onSuccess = { entries ->
                    _uiState.value = _uiState.value.copy(
                        todayEntries = entries,
                        error = _uiState.value.error // preserve projects error if any
                    )
                },
                onFailure = { /* silently fail for entries — projects are primary */ }
            )
        }
    }

    fun selectProject(projectId: Long) {
        _uiState.value = _uiState.value.copy(
            selectedProjectId = projectId,
            hours = "",
            note = ""
        )
    }

    fun deselectProject() {
        _uiState.value = _uiState.value.copy(
            selectedProjectId = null,
            hours = "",
            note = ""
        )
    }

    fun setHours(value: String) {
        _uiState.value = _uiState.value.copy(hours = value)
    }

    fun setNote(value: String) {
        _uiState.value = _uiState.value.copy(note = value)
    }

    fun startEdit(entryId: Long) {
        val entry = _uiState.value.todayEntries.find { it.id == entryId } ?: return
        _uiState.value = _uiState.value.copy(
            editingEntryId = entryId,
            selectedProjectId = entry.projectId,
            hours = (entry.durationMinutes / 60.0).let {
                if (it == it.toLong().toDouble()) it.toLong().toString() else it.toString()
            },
            note = entry.note ?: ""
        )
    }

    fun cancelEdit() {
        _uiState.value = _uiState.value.copy(
            editingEntryId = null,
            selectedProjectId = null,
            hours = "",
            note = ""
        )
    }

    fun updateEntry() {
        val state = _uiState.value
        val entryId = state.editingEntryId ?: return
        val hours = state.hours.toDoubleOrNull() ?: 0.0
        if (hours <= 0) {
            _events.trySend(TimeEntryEvent.ShowSnackbar("Please enter hours greater than 0"))
            return
        }
        val durationMinutes = (hours * 60).roundToInt()

        _uiState.value = _uiState.value.copy(isSubmitting = true)
        viewModelScope.launch {
            val result = timeEntryRepository.updateTimeEntry(
                entryId = entryId,
                durationMinutes = durationMinutes,
                note = state.note.ifBlank { null }
            )
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        editingEntryId = null,
                        selectedProjectId = null,
                        hours = "",
                        note = ""
                    )
                    _events.trySend(TimeEntryEvent.ShowSnackbar("Updated! ✅"))
                    refresh()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isSubmitting = false)
                    _events.trySend(TimeEntryEvent.ShowSnackbar(
                        error.message ?: "Connection lost. Your data is safe."
                    ))
                }
            )
        }
    }

    fun submitEntry() {
        val state = _uiState.value
        val hours = state.hours.toDoubleOrNull() ?: 0.0
        if (hours <= 0) {
            _events.trySend(TimeEntryEvent.ShowSnackbar("Please enter hours greater than 0"))
            return
        }
        val projectId = state.selectedProjectId ?: return
        val durationMinutes = (hours * 60).roundToInt()

        _uiState.value = _uiState.value.copy(isSubmitting = true)
        viewModelScope.launch {
            val result = timeEntryRepository.createTimeEntry(
                projectId = projectId,
                entryDate = state.entryDate,
                durationMinutes = durationMinutes,
                note = state.note.ifBlank { null }
            )
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        selectedProjectId = null,
                        hours = "",
                        note = ""
                    )
                    _events.trySend(TimeEntryEvent.EntrySubmitted)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isSubmitting = false)
                    _events.trySend(TimeEntryEvent.ShowSnackbar(
                        error.message ?: "Connection lost. Your data is safe."
                    ))
                }
            )
        }
    }

    fun setEntryDate(dateString: String) {
        _uiState.value = _uiState.value.copy(entryDate = dateString)
        refresh()
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        viewModelScope.launch {
            val projectsDeferred = async { projectMemberRepository.getMyProjects() }
            val entriesDeferred = async { timeEntryRepository.getTimeEntries(_uiState.value.entryDate) }

            val projectsResult = projectsDeferred.await()
            val entriesResult = entriesDeferred.await()

            projectsResult.fold(
                onSuccess = { projects ->
                    _uiState.value = _uiState.value.copy(
                        assignedProjects = projects,
                        isRefreshing = false,
                        error = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        error = error.message
                    )
                }
            )

            entriesResult.fold(
                onSuccess = { entries ->
                    _uiState.value = _uiState.value.copy(todayEntries = entries)
                },
                onFailure = { /* ignore */ }
            )
        }
    }

    fun clearEvent() {
        // Channel-based events are consumed once — no explicit clearing needed
    }
}
