package com.qizhi.pwt.ui.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.remote.dto.ProjectMemberResponse
import com.qizhi.pwt.data.remote.dto.UserResponse
import com.qizhi.pwt.data.repository.ProjectMemberRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProjectDetailUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val members: List<ProjectMemberResponse> = emptyList(),
    val showAddMemberDialog: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<UserResponse> = emptyList(),
    val isSearching: Boolean = false,
    val memberToRemove: ProjectMemberResponse? = null,
    val isRemoving: Boolean = false
)

sealed class ProjectDetailEvent {
    data class ShowSnackbar(val message: String) : ProjectDetailEvent()
    data class MemberAdded(val userName: String) : ProjectDetailEvent()
    data class MemberRemoved(val userName: String) : ProjectDetailEvent()
}

@HiltViewModel
class ProjectDetailViewModel @Inject constructor(
    private val projectMemberRepository: ProjectMemberRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectDetailUiState())
    val uiState: StateFlow<ProjectDetailUiState> = _uiState.asStateFlow()

    private val _events = MutableStateFlow<ProjectDetailEvent?>(null)
    val events: StateFlow<ProjectDetailEvent?> = _events.asStateFlow()

    private var currentProjectId: Long = 0
    private var loadMembersJob: Job? = null

    fun loadProjectDetails(projectId: Long) {
        currentProjectId = projectId
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        loadMembers()
    }

    fun refresh(projectId: Long) {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        loadMembers()
    }

    private fun loadMembers() {
        loadMembersJob?.cancel()
        loadMembersJob = viewModelScope.launch {
            val result = projectMemberRepository.getManagedProjects()
            result.fold(
                onSuccess = { projects ->
                    val project = projects.find { it.id == currentProjectId }
                    _uiState.value = _uiState.value.copy(
                        members = project?.members ?: emptyList(),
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

    fun showAddMemberDialog() {
        _uiState.value = _uiState.value.copy(
            showAddMemberDialog = true,
            searchQuery = "",
            searchResults = emptyList()
        )
        loadAllUsers()
    }

    fun dismissAddMemberDialog() {
        _uiState.value = _uiState.value.copy(
            showAddMemberDialog = false,
            searchQuery = "",
            searchResults = emptyList()
        )
    }

    fun searchUsers(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        if (query.isBlank()) {
            loadAllUsers()
            return
        }
        _uiState.value = _uiState.value.copy(isSearching = true)
        viewModelScope.launch {
            val result = projectMemberRepository.getBasicUsers()
            result.fold(
                onSuccess = { users ->
                    val filtered = users.filter {
                        it.displayName.contains(query, ignoreCase = true) ||
                                it.username.contains(query, ignoreCase = true)
                    }
                    _uiState.value = _uiState.value.copy(
                        searchResults = filtered,
                        isSearching = false
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isSearching = false)
                    _events.value = ProjectDetailEvent.ShowSnackbar(
                        "Failed to load users. Please try again."
                    )
                }
            )
        }
    }

    private fun loadAllUsers() {
        _uiState.value = _uiState.value.copy(isSearching = true)
        viewModelScope.launch {
            val result = projectMemberRepository.getBasicUsers()
            result.fold(
                onSuccess = { users ->
                    _uiState.value = _uiState.value.copy(
                        searchResults = users,
                        isSearching = false
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isSearching = false)
                    _events.value = ProjectDetailEvent.ShowSnackbar(
                        "Failed to load users. Please try again."
                    )
                }
            )
        }
    }

    fun addMember(userId: Long) {
        viewModelScope.launch {
            val result = projectMemberRepository.addMember(currentProjectId, userId)
            result.fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        showAddMemberDialog = false
                    )
                    loadMembers()
                    _events.value = ProjectDetailEvent.MemberAdded(response.userName)
                },
                onFailure = { error ->
                    _events.value = ProjectDetailEvent.ShowSnackbar(
                        error.message ?: "Failed to add member"
                    )
                }
            )
        }
    }

    fun showRemoveConfirmation(member: ProjectMemberResponse) {
        _uiState.value = _uiState.value.copy(memberToRemove = member)
    }

    fun dismissRemoveConfirmation() {
        _uiState.value = _uiState.value.copy(memberToRemove = null)
    }

    fun removeMember(projectId: Long) {
        val member = _uiState.value.memberToRemove ?: return
        _uiState.value = _uiState.value.copy(isRemoving = true)
        viewModelScope.launch {
            val result = projectMemberRepository.removeMember(projectId, member.userId)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isRemoving = false,
                        memberToRemove = null
                    )
                    loadMembers()
                    _events.value = ProjectDetailEvent.MemberRemoved(member.userName)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isRemoving = false)
                    _events.value = ProjectDetailEvent.ShowSnackbar(
                        error.message ?: "Failed to remove member"
                    )
                }
            )
        }
    }

    fun clearEvent() {
        _events.value = null
    }
}
