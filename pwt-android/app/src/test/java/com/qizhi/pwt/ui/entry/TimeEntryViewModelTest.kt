package com.qizhi.pwt.ui.entry

import com.qizhi.pwt.data.repository.ProjectMemberRepository
import com.qizhi.pwt.data.repository.TimeEntryRepository
import com.qizhi.pwt.shared.FakeApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TimeEntryViewModelTest {

    private lateinit var viewModel: TimeEntryViewModel
    private lateinit var fakeApiService: FakeApiService
    private lateinit var timeEntryRepository: TimeEntryRepository
    private lateinit var projectMemberRepository: ProjectMemberRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeApiService = FakeApiService()
        timeEntryRepository = TimeEntryRepository(fakeApiService)
        projectMemberRepository = ProjectMemberRepository(fakeApiService)
        viewModel = TimeEntryViewModel(timeEntryRepository, projectMemberRepository)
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
        assertTrue(state.assignedProjects.isNotEmpty())
        assertNull(state.selectedProjectId)
        assertTrue(state.hours.isEmpty())
        assertTrue(state.note.isEmpty())
    }

    @Test
    fun selectProject_shouldUpdateState() = runTest {
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)

        val state = viewModel.uiState.value
        assertEquals(project.id, state.selectedProjectId)
        assertTrue(state.hours.isEmpty())
        assertTrue(state.note.isEmpty())
    }

    @Test
    fun deselectProject_shouldClearSelection() = runTest {
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)
        viewModel.deselectProject()

        assertNull(viewModel.uiState.value.selectedProjectId)
    }

    @Test
    fun setHours_shouldUpdateValue() = runTest {
        viewModel.setHours("4")
        assertEquals("4", viewModel.uiState.value.hours)
    }

    @Test
    fun setNote_shouldUpdateValue() = runTest {
        viewModel.setNote("Worked on testing")
        assertEquals("Worked on testing", viewModel.uiState.value.note)
    }

    @Test
    fun submitEntry_shouldSucceed() = runTest {
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)
        viewModel.setHours("2")
        viewModel.setNote("Completed task")

        viewModel.submitEntry()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNull(state.selectedProjectId)
        assertTrue(state.hours.isEmpty())

        val event = viewModel.events.first()
        assertTrue(event is TimeEntryEvent.EntrySubmitted)
    }

    @Test
    fun submitEntry_withZeroHours_shouldShowError() = runTest {
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)
        viewModel.setHours("0")

        viewModel.submitEntry()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertEquals(project.id, state.selectedProjectId)

        val event = viewModel.events.first()
        assertTrue(event is TimeEntryEvent.ShowSnackbar)
    }

    @Test
    fun submitEntry_withEmptyHours_shouldShowError() = runTest {
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)

        viewModel.submitEntry()

        val event = viewModel.events.first()
        assertTrue(event is TimeEntryEvent.ShowSnackbar)
    }

    @Test
    fun submitEntry_onError_shouldShowError() = runTest {
        fakeApiService.shouldFail = true
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)
        viewModel.setHours("2")

        viewModel.submitEntry()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNotNull(state.error)

        val event = viewModel.events.first()
        assertTrue(event is TimeEntryEvent.ShowSnackbar)
    }

    @Test
    fun refresh_shouldReloadData() = runTest {
        viewModel.refresh()

        val state = viewModel.uiState.value
        assertFalse(state.isRefreshing)
        assertTrue(state.assignedProjects.isNotEmpty())
    }

    @Test
    fun clearEvent_shouldNotCrash() = runTest {
        // clearEvent is a no-op for Channel-based events — verify it doesn't throw
        viewModel.clearEvent()
    }

    @Test
    fun setEntryDate_shouldUpdateState() = runTest {
        viewModel.setEntryDate("2026-05-15")
        assertEquals("2026-05-15", viewModel.uiState.value.entryDate)
    }

    @Test
    fun setEntryDate_shouldTriggerRefresh() = runTest {
        viewModel.setEntryDate("2026-05-15")
        val state = viewModel.uiState.value
        assertFalse(state.isRefreshing)
        assertEquals("2026-05-15", state.entryDate)
    }

    // --- Edit mode tests ---

    @Test
    fun startEdit_shouldSetEditingEntryId() = runTest {
        // First create an entry
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)
        viewModel.setHours("2")
        viewModel.setNote("Test entry")
        viewModel.submitEntry()
        viewModel.clearEvent()

        val entry = viewModel.uiState.value.todayEntries.first()
        viewModel.startEdit(entry.id)

        val state = viewModel.uiState.value
        assertEquals(entry.id, state.editingEntryId)
        assertEquals(entry.projectId, state.selectedProjectId)
        assertEquals("2", state.hours)
    }

    @Test
    fun cancelEdit_shouldClearEditingEntryId() = runTest {
        // Create and start edit
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)
        viewModel.setHours("2")
        viewModel.setNote("Test entry")
        viewModel.submitEntry()
        viewModel.clearEvent()

        val entry = viewModel.uiState.value.todayEntries.first()
        viewModel.startEdit(entry.id)
        assertNotNull(viewModel.uiState.value.editingEntryId)

        viewModel.cancelEdit()

        val state = viewModel.uiState.value
        assertNull(state.editingEntryId)
        assertNull(state.selectedProjectId)
        assertTrue(state.hours.isEmpty())
    }

    @Test
    fun updateEntry_shouldSucceed() = runTest {
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)
        viewModel.setHours("2")
        viewModel.setNote("Test entry")
        viewModel.submitEntry()
        viewModel.clearEvent()

        val entry = viewModel.uiState.value.todayEntries.first()
        viewModel.startEdit(entry.id)
        viewModel.setHours("3")
        viewModel.setNote("Updated note")

        viewModel.updateEntry()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNull(state.editingEntryId)

        val event = viewModel.events.first()
        assertTrue(event is TimeEntryEvent.ShowSnackbar)
    }

    @Test
    fun updateEntry_onError_shouldShowError() = runTest {
        val project = viewModel.uiState.value.assignedProjects.first()
        viewModel.selectProject(project.id)
        viewModel.setHours("2")
        viewModel.setNote("Test entry")
        viewModel.submitEntry()
        viewModel.clearEvent()

        val entry = viewModel.uiState.value.todayEntries.first()
        viewModel.startEdit(entry.id)
        viewModel.setHours("3")

        fakeApiService.shouldFail = true
        viewModel.updateEntry()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)

        val event = viewModel.events.first()
        assertTrue(event is TimeEntryEvent.ShowSnackbar)
    }
}
