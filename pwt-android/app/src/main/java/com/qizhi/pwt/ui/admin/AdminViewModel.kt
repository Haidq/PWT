package com.qizhi.pwt.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.repository.AdminRepository
import com.qizhi.pwt.data.remote.dto.UserRequest
import com.qizhi.pwt.data.remote.dto.UserResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminUiState(
    val users: List<UserResponse> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val showCreateForm: Boolean = false,
    val showEditForm: Boolean = false,
    val editingUser: UserResponse? = null,
    val userToDeactivate: UserResponse? = null,
    val isSaving: Boolean = false
)

sealed class AdminEvent {
    data class ShowSnackbar(val message: String) : AdminEvent()
    data class UserCreated(val username: String, val temporaryPassword: String) : AdminEvent()
    data class UserDeactivated(val username: String) : AdminEvent()
}

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AdminEvent>()
    val events: SharedFlow<AdminEvent> = _events.asSharedFlow()

    init {
        loadUsers()
    }

    fun clearEvent() {
        // Events use SharedFlow (no replay), so clear is a no-op
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        loadUsers()
    }

    fun loadUsers() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            val result = adminRepository.getAllUsers()
            result.fold(
                onSuccess = { users ->
                    _uiState.value = _uiState.value.copy(
                        users = users,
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

    fun showCreateForm() {
        _uiState.value = _uiState.value.copy(showCreateForm = true)
    }

    fun showEditForm(user: UserResponse) {
        _uiState.value = _uiState.value.copy(showEditForm = true, editingUser = user)
    }

    fun dismissForm() {
        _uiState.value = _uiState.value.copy(
            showCreateForm = false,
            showEditForm = false,
            editingUser = null
        )
    }

    fun showDeactivateDialog(user: UserResponse) {
        _uiState.value = _uiState.value.copy(userToDeactivate = user)
    }

    fun dismissDeactivateDialog() {
        _uiState.value = _uiState.value.copy(userToDeactivate = null)
    }

    fun createUser(request: UserRequest) {
        _uiState.value = _uiState.value.copy(isSaving = true)
        viewModelScope.launch {
            val result = adminRepository.createUser(request)
            result.fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        showCreateForm = false
                    )
                    loadUsers()
                    _events.tryEmit(AdminEvent.UserCreated(
                        username = response.username,
                        temporaryPassword = response.temporaryPassword ?: ""
                    ))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = error.message
                    )
                    _events.tryEmit(AdminEvent.ShowSnackbar(
                        error.message ?: "Failed to create user"
                    ))
                }
            )
        }
    }

    fun updateUser(id: Long, request: UserRequest) {
        _uiState.value = _uiState.value.copy(isSaving = true)
        viewModelScope.launch {
            val result = adminRepository.updateUser(id, request)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        showEditForm = false,
                        editingUser = null
                    )
                    loadUsers()
                    _events.tryEmit(AdminEvent.ShowSnackbar("User updated successfully"))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = error.message
                    )
                    _events.tryEmit(AdminEvent.ShowSnackbar(
                        error.message ?: "Failed to update user"
                    ))
                }
            )
        }
    }

    fun deactivateUser() {
        val user = _uiState.value.userToDeactivate ?: return
        _uiState.value = _uiState.value.copy(isSaving = true)
        viewModelScope.launch {
            val result = adminRepository.deactivateUser(user.id)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        userToDeactivate = null
                    )
                    loadUsers()
                    _events.tryEmit(AdminEvent.UserDeactivated(username = user.username))
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = error.message
                    )
                    _events.tryEmit(AdminEvent.ShowSnackbar(
                        error.message ?: "Failed to deactivate user"
                    ))
                }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
