package com.qizhi.pwt.ui.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qizhi.pwt.data.remote.dto.ProjectRequest
import com.qizhi.pwt.data.remote.dto.ProjectResponse
import com.qizhi.pwt.data.remote.dto.UserResponse
import com.qizhi.pwt.data.repository.AdminRepository
import com.qizhi.pwt.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProjectsUiState(
    val projects: List<ProjectResponse> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val showCreateForm: Boolean = false,
    val showEditForm: Boolean = false,
    val editingProject: ProjectResponse? = null,
    val projectToDeactivate: ProjectResponse? = null,
    val showAssignPmDialog: Boolean = false,
    val projectToAssignPm: ProjectResponse? = null,
    val availablePms: List<UserResponse> = emptyList(),
    val isSaving: Boolean = false,
    val codeAvailable: Boolean? = null,
    val codeChecking: Boolean = false
)

sealed class ProjectEvent {
    data class ShowSnackbar(val message: String) : ProjectEvent()
    data class ProjectCreated(val projectName: String) : ProjectEvent()
    data class ProjectDeactivated(val projectName: String) : ProjectEvent()
    data class PmAssigned(val projectName: String, val pmName: String) : ProjectEvent()
}

@HiltViewModel
class ProjectViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectsUiState())
    val uiState: StateFlow<ProjectsUiState> = _uiState.asStateFlow()

    private val _events = MutableStateFlow<ProjectEvent?>(null)
    val events: StateFlow<ProjectEvent?> = _events.asStateFlow()

    private var codeCheckJob: Job? = null

    init {
        loadProjects()
    }

    fun checkCodeDebounced(code: String) {
        codeCheckJob?.cancel()
        if (code.isBlank()) {
            _uiState.value = _uiState.value.copy(codeAvailable = null, codeChecking = false)
            return
        }
        _uiState.value = _uiState.value.copy(codeChecking = true)
        codeCheckJob = viewModelScope.launch {
            delay(400) // debounce
            val result = projectRepository.checkCode(code)
            result.fold(
                onSuccess = { available ->
                    _uiState.value = _uiState.value.copy(
                        codeAvailable = available,
                        codeChecking = false
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(
                        codeAvailable = null,
                        codeChecking = false
                    )
                }
            )
        }
    }

    fun clearEvent() {
        _events.value = null
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        loadProjects()
    }

    fun loadProjects() {
        viewModelScope.launch {
            val result = projectRepository.getProjects()
            result.fold(
                onSuccess = { projects ->
                    _uiState.value = _uiState.value.copy(
                        projects = projects,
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

    fun showEditForm(project: ProjectResponse) {
        _uiState.value = _uiState.value.copy(showEditForm = true, editingProject = project)
    }

    fun dismissForm() {
        _uiState.value = _uiState.value.copy(
            showCreateForm = false,
            showEditForm = false,
            editingProject = null
        )
    }

    fun showAssignPmDialog(project: ProjectResponse) {
        _uiState.value = _uiState.value.copy(showAssignPmDialog = true, projectToAssignPm = project)
        loadAvailablePms()
    }

    fun dismissAssignPmDialog() {
        _uiState.value = _uiState.value.copy(
            showAssignPmDialog = false,
            projectToAssignPm = null,
            availablePms = emptyList()
        )
    }

    fun showDeactivateDialog(project: ProjectResponse) {
        _uiState.value = _uiState.value.copy(projectToDeactivate = project)
    }

    fun dismissDeactivateDialog() {
        _uiState.value = _uiState.value.copy(projectToDeactivate = null)
    }

    private fun loadAvailablePms() {
        viewModelScope.launch {
            val result = adminRepository.getAllUsers()
            result.fold(
                onSuccess = { users ->
                    val pms = users.filter { it.active && (it.role == "PM" || it.role == "PMO") }
                    _uiState.value = _uiState.value.copy(availablePms = pms)
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(availablePms = emptyList())
                }
            )
        }
    }

    fun createProject(request: ProjectRequest) {
        _uiState.value = _uiState.value.copy(isSaving = true)
        viewModelScope.launch {
            val result = projectRepository.createProject(request)
            result.fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        showCreateForm = false
                    )
                    loadProjects()
                    _events.value = ProjectEvent.ProjectCreated(projectName = response.name)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = error.message
                    )
                    _events.value = ProjectEvent.ShowSnackbar(
                        error.message ?: "Failed to create project"
                    )
                }
            )
        }
    }

    fun updateProject(id: Long, request: ProjectRequest) {
        _uiState.value = _uiState.value.copy(isSaving = true)
        viewModelScope.launch {
            val result = projectRepository.updateProject(id, request)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        showEditForm = false,
                        editingProject = null
                    )
                    loadProjects()
                    _events.value = ProjectEvent.ShowSnackbar("Project updated successfully")
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = error.message
                    )
                    _events.value = ProjectEvent.ShowSnackbar(
                        error.message ?: "Failed to update project"
                    )
                }
            )
        }
    }

    fun assignPm(projectId: Long, pmUserId: Long) {
        _uiState.value = _uiState.value.copy(isSaving = true)
        viewModelScope.launch {
            val result = projectRepository.assignPm(projectId, pmUserId)
            result.fold(
                onSuccess = { response ->
                    val pmName = response.pmName ?: ""
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        showAssignPmDialog = false,
                        projectToAssignPm = null
                    )
                    loadProjects()
                    val project = _uiState.value.projects.find { it.id == projectId }
                    _events.value = ProjectEvent.PmAssigned(
                        projectName = project?.name ?: "",
                        pmName = pmName
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = error.message
                    )
                    _events.value = ProjectEvent.ShowSnackbar(
                        error.message ?: "Failed to assign PM"
                    )
                }
            )
        }
    }

    fun deactivateProject() {
        val project = _uiState.value.projectToDeactivate ?: return
        _uiState.value = _uiState.value.copy(isSaving = true)
        viewModelScope.launch {
            val result = projectRepository.deactivateProject(project.id)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        projectToDeactivate = null
                    )
                    loadProjects()
                    _events.value = ProjectEvent.ProjectDeactivated(projectName = project.name)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = error.message
                    )
                    _events.value = ProjectEvent.ShowSnackbar(
                        error.message ?: "Failed to deactivate project"
                    )
                }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
