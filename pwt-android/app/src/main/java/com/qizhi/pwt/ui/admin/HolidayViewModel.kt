package com.qizhi.pwt.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.remote.dto.HolidayRequest
import com.qizhi.pwt.data.remote.dto.HolidayResponse
import com.qizhi.pwt.data.repository.HolidayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HolidayUiState(
    val holidays: List<HolidayResponse> = emptyList(),
    val selectedYear: Int = LocalDate.now().year,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSaving: Boolean = false
)

sealed class HolidayEvent {
    data class ShowSnackbar(val message: String) : HolidayEvent()
}

@HiltViewModel
class HolidayViewModel @Inject constructor(
    private val holidayRepository: HolidayRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HolidayUiState())
    val uiState: StateFlow<HolidayUiState> = _uiState.asStateFlow()

    private val _events = Channel<HolidayEvent>(Channel.CONFLATED)
    val events = _events.receiveAsFlow()

    init {
        loadHolidays()
    }

    fun loadHolidays() {
        val year = _uiState.value.selectedYear
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val result = holidayRepository.getHolidays(year)
            result.fold(
                onSuccess = { holidays ->
                    _uiState.value = _uiState.value.copy(
                        holidays = holidays,
                        isLoading = false,
                        error = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                    _events.send(HolidayEvent.ShowSnackbar(
                        error.message ?: "Failed to load holidays"
                    ))
                }
            )
        }
    }

    fun setYear(year: Int) {
        if (year == _uiState.value.selectedYear) return
        _uiState.value = _uiState.value.copy(selectedYear = year)
        loadHolidays()
    }

    fun createHoliday(date: String, name: String, type: String) {
        _uiState.value = _uiState.value.copy(isSaving = true, error = null)
        viewModelScope.launch {
            val result = holidayRepository.createHoliday(HolidayRequest(date, name, type))
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isSaving = false)
                    loadHolidays()
                    _events.send(HolidayEvent.ShowSnackbar("Holiday created"))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isSaving = false)
                    _events.send(HolidayEvent.ShowSnackbar(
                        error.message ?: "Failed to create holiday"
                    ))
                }
            )
        }
    }

    fun updateHoliday(id: Long, date: String, name: String, type: String) {
        _uiState.value = _uiState.value.copy(isSaving = true, error = null)
        viewModelScope.launch {
            val result = holidayRepository.updateHoliday(id, HolidayRequest(date, name, type))
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isSaving = false)
                    loadHolidays()
                    _events.send(HolidayEvent.ShowSnackbar("Holiday updated"))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isSaving = false)
                    _events.send(HolidayEvent.ShowSnackbar(
                        error.message ?: "Failed to update holiday"
                    ))
                }
            )
        }
    }

    fun deleteHoliday(id: Long) {
        _uiState.value = _uiState.value.copy(isSaving = true, error = null)
        viewModelScope.launch {
            val result = holidayRepository.deleteHoliday(id)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isSaving = false)
                    loadHolidays()
                    _events.send(HolidayEvent.ShowSnackbar("Holiday deleted"))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isSaving = false)
                    _events.send(HolidayEvent.ShowSnackbar(
                        error.message ?: "Failed to delete holiday"
                    ))
                }
            )
        }
    }
}
