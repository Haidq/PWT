package com.qizhi.pwt.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.remote.dto.ProjectSummaryResponse
import com.qizhi.pwt.data.repository.DashboardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val summaries: List<ProjectSummaryResponse> = emptyList(),
    val selectedPeriod: String = "daily",
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

sealed class DashboardEvent {
    data class ShowSnackbar(val message: String) : DashboardEvent()
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _events = Channel<DashboardEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadSummary()
    }

    fun loadSummary() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val result = dashboardRepository.getSummary(_uiState.value.selectedPeriod)
            result.fold(
                onSuccess = { summaries ->
                    _uiState.value = _uiState.value.copy(
                        summaries = summaries,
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
        loadSummary()
    }

    fun selectPeriod(period: String) {
        if (_uiState.value.selectedPeriod != period) {
            _uiState.value = _uiState.value.copy(selectedPeriod = period, summaries = emptyList(), isLoading = true)
            loadSummary()
        }
    }
}
