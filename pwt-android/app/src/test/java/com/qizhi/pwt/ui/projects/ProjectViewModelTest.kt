package com.qizhi.pwt.ui.projects

import com.qizhi.pwt.data.repository.AdminRepository
import com.qizhi.pwt.data.repository.ProjectRepository
import com.qizhi.pwt.shared.FakeApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectViewModelTest {

    private lateinit var viewModel: ProjectViewModel
    private lateinit var fakeApiService: FakeApiService
    private lateinit var projectRepository: ProjectRepository
    private lateinit var adminRepository: AdminRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeApiService = FakeApiService()
        projectRepository = ProjectRepository(fakeApiService)
        adminRepository = AdminRepository(fakeApiService)
        viewModel = ProjectViewModel(projectRepository, adminRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_shouldLoadProjects() = runTest {
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(2, state.projects.size)
        assertFalse(state.showCreateForm)
        assertFalse(state.showEditForm)
        assertFalse(state.showAssignPmDialog)
        assertNull(state.projectToDeactivate)
        assertFalse(state.isSaving)
    }

    @Test
    fun refresh_shouldReloadProjects() = runTest {
        viewModel.refresh()
        val state = viewModel.uiState.value
        assertEquals(2, state.projects.size)
        assertFalse(state.isRefreshing)
    }

    @Test
    fun showCreateForm_shouldUpdateState() = runTest {
        viewModel.showCreateForm()
        assertTrue(viewModel.uiState.value.showCreateForm)
    }

    @Test
    fun dismissForm_shouldResetFormState() = runTest {
        viewModel.showCreateForm()
        viewModel.dismissForm()
        assertFalse(viewModel.uiState.value.showCreateForm)
    }

    @Test
    fun showEditForm_shouldSetEditingProject() = runTest {
        val project = viewModel.uiState.value.projects.first()
        viewModel.showEditForm(project)
        assertTrue(viewModel.uiState.value.showEditForm)
        assertEquals(project, viewModel.uiState.value.editingProject)
    }

    @Test
    fun showDeactivateDialog_shouldSetProjectToDeactivate() = runTest {
        val project = viewModel.uiState.value.projects.first()
        viewModel.showDeactivateDialog(project)
        assertEquals(project, viewModel.uiState.value.projectToDeactivate)
    }

    @Test
    fun dismissDeactivateDialog_shouldClearProjectToDeactivate() = runTest {
        val project = viewModel.uiState.value.projects.first()
        viewModel.showDeactivateDialog(project)
        viewModel.dismissDeactivateDialog()
        assertNull(viewModel.uiState.value.projectToDeactivate)
    }

    @Test
    fun createProject_shouldAddProjectAndFireEvent() = runTest {
        viewModel.showCreateForm()

        val request = ProjectRequest("New Project", "NEW-001", "Description")
        viewModel.createProject(request)

        val state = viewModel.uiState.value
        assertFalse(state.showCreateForm)
        assertFalse(state.isSaving)

        val event = viewModel.events.value
        assertTrue(event is ProjectEvent.ProjectCreated)
        assertEquals("New Project", (event as ProjectEvent.ProjectCreated).projectName)
    }

    @Test
    fun createProject_onError_shouldShowError() = runTest {
        fakeApiService.shouldFail = true
        viewModel.showCreateForm()

        val request = ProjectRequest("New", "DUP", null)
        viewModel.createProject(request)

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertNotNull(state.error)

        val event = viewModel.events.value
        assertTrue(event is ProjectEvent.ShowSnackbar)
    }

    @Test
    fun updateProject_shouldModifyProject() = runTest {
        val project = viewModel.uiState.value.projects.first()
        viewModel.showEditForm(project)

        val request = ProjectRequest("Updated Alpha", "ALPHA-001", "Updated description")
        viewModel.updateProject(1L, request)

        val state = viewModel.uiState.value
        assertFalse(state.showEditForm)
        assertNull(state.editingProject)
        assertFalse(state.isSaving)
    }

    @Test
    fun updateProject_onError_shouldShowError() = runTest {
        fakeApiService.shouldFail = true
        val project = viewModel.uiState.value.projects.first()
        viewModel.showEditForm(project)

        val request = ProjectRequest("Updated", "NEW-CODE", null)
        viewModel.updateProject(1L, request)

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertNotNull(state.error)
    }

    @Test
    fun deactivateProject_shouldUpdateStatus() = runTest {
        val project = viewModel.uiState.value.projects[0]
        viewModel.showDeactivateDialog(project)
        viewModel.deactivateProject()

        val state = viewModel.uiState.value
        assertNull(state.projectToDeactivate)
        assertFalse(state.isSaving)

        val event = viewModel.events.value
        assertTrue(event is ProjectEvent.ProjectDeactivated)
    }

    @Test
    fun deactivateProject_onError_shouldShowError() = runTest {
        fakeApiService.shouldFail = true
        val project = viewModel.uiState.value.projects.first()
        viewModel.showDeactivateDialog(project)
        viewModel.deactivateProject()

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertNotNull(state.error)
    }

    @Test
    fun assignPm_shouldUpdateProject() = runTest {
        viewModel.assignPm(1L, 2L)

        val event = viewModel.events.value
        assertTrue(event is ProjectEvent.PmAssigned)
    }

    @Test
    fun loadProjects_onError_shouldShowError() = runTest {
        fakeApiService.shouldFail = true

        viewModel = ProjectViewModel(ProjectRepository(fakeApiService), AdminRepository(fakeApiService))

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.error)
        assertTrue(state.projects.isEmpty())
    }

    @Test
    fun events_shouldBeConsumedOnClear() = runTest {
        viewModel.clearEvent()
        assertNull(viewModel.events.value)
    }
}
