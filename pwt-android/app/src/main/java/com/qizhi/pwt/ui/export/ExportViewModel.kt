package com.qizhi.pwt.ui.export

import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.ProjectResponse
import com.qizhi.pwt.data.remote.dto.UserResponse
import com.qizhi.pwt.data.repository.ExportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import javax.inject.Inject

data class ExportUiState(
    val selectedFormat: String = "csv",
    val dateFrom: LocalDate? = null,
    val dateTo: LocalDate? = null,
    val selectedProject: ProjectResponse? = null,
    val selectedUser: UserResponse? = null,
    val projects: List<ProjectResponse> = emptyList(),
    val users: List<UserResponse> = emptyList(),
    val isExporting: Boolean = false,
    val isPmo: Boolean = false,
    val error: String? = null
)

sealed class ExportEvent {
    data class ExportSuccess(val file: File) : ExportEvent()
    data class ExportError(val message: String) : ExportEvent()
}

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val exportRepository: ExportRepository,
    private val apiService: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExportUiState())
    val uiState: StateFlow<ExportUiState> = _uiState.asStateFlow()

    private val _events = Channel<ExportEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun initialize(isPmo: Boolean) {
        _uiState.value = _uiState.value.copy(isPmo = isPmo)
        viewModelScope.launch {
            loadProjects()
            if (isPmo) {
                loadUsers()
            }
        }
    }

    private suspend fun loadProjects() {
        try {
            val response = if (_uiState.value.isPmo) {
                apiService.getProjects()
            } else {
                apiService.getManagedProjects()
            }
            if (response.isSuccessful) {
                _uiState.value = _uiState.value.copy(
                    projects = response.body() ?: emptyList()
                )
            }
        } catch (_: Exception) { }
    }

    private suspend fun loadUsers() {
        try {
            val response = apiService.getBasicUsers()
            if (response.isSuccessful) {
                _uiState.value = _uiState.value.copy(
                    users = response.body() ?: emptyList()
                )
            }
        } catch (_: Exception) { }
    }

    fun setFormat(format: String) {
        _uiState.value = _uiState.value.copy(selectedFormat = format)
    }

    fun setDateFrom(date: LocalDate) {
        _uiState.value = _uiState.value.copy(dateFrom = date)
    }

    fun setDateTo(date: LocalDate) {
        _uiState.value = _uiState.value.copy(dateTo = date)
    }

    fun setProject(project: ProjectResponse?) {
        _uiState.value = _uiState.value.copy(selectedProject = project)
    }

    fun setUser(user: UserResponse?) {
        _uiState.value = _uiState.value.copy(selectedUser = user)
    }

    fun export() {
        val state = _uiState.value
        val dateFrom = state.dateFrom ?: return
        val dateTo = state.dateTo ?: return

        if (dateFrom.isAfter(dateTo)) {
            _events.trySend(ExportEvent.ExportError("Date from must be before date to"))
            return
        }

        _uiState.value = state.copy(isExporting = true, error = null)

        viewModelScope.launch {
            val result = exportRepository.exportData(
                format = state.selectedFormat,
                dateFrom = dateFrom,
                dateTo = dateTo,
                projectId = state.selectedProject?.id,
                userId = if (state.isPmo) state.selectedUser?.id else null
            )
            result.fold(
                onSuccess = { file ->
                    _uiState.value = _uiState.value.copy(isExporting = false)
                    _events.trySend(ExportEvent.ExportSuccess(file))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isExporting = false)
                    _events.trySend(ExportEvent.ExportError(
                        error.message ?: "Export failed"
                    ))
                }
            )
        }
    }
}
