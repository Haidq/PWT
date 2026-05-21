package com.qizhi.pwt.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.remote.dto.AdminSummaryResponse
import com.qizhi.pwt.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminDashboardUiState(
    val summary: AdminSummaryResponse? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadSummary()
    }

    fun loadSummary() {
        loadJob?.cancel()
        _uiState.value = AdminDashboardUiState(isLoading = true)
        loadJob = viewModelScope.launch {
            val result = adminRepository.getAdminSummary()
            result.fold(
                onSuccess = { summary ->
                    _uiState.value = AdminDashboardUiState(summary = summary, isLoading = false)
                },
                onFailure = { error ->
                    _uiState.value = AdminDashboardUiState(
                        error = error.message ?: "Failed to load summary",
                        isLoading = false
                    )
                }
            )
        }
    }
}
