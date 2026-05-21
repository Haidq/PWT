package com.qizhi.pwt.data.repository

import com.qizhi.pwt.shared.FakeApiService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ProjectRepositoryTest {

    private lateinit var repository: ProjectRepository
    private lateinit var fakeApiService: FakeApiService

    @Before
    fun setUp() {
        fakeApiService = FakeApiService()
        repository = ProjectRepository(fakeApiService)
    }

    @Test
    fun getProjects_shouldReturnProjectList() = runTest {
        val result = repository.getProjects()

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("Project Alpha", result.getOrNull()?.get(0)?.name)
    }

    @Test
    fun getProjects_onError_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true

        val result = repository.getProjects()

        assertTrue(result.isFailure)
    }

    @Test
    fun createProject_shouldReturnNewProject() = runTest {
        val request = ProjectRequest("New Project", "NEW-001", "Description")
        val result = repository.createProject(request)

        assertTrue(result.isSuccess)
        assertEquals("New Project", result.getOrNull()?.name)
        assertEquals("NEW-001", result.getOrNull()?.code)
    }

    @Test
    fun createProject_duplicateCode_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val request = ProjectRequest("Duplicate", "DUP", null)

        val result = repository.createProject(request)

        assertTrue(result.isFailure)
        assertEquals("Project code already exists", result.exceptionOrNull()?.message)
    }

    @Test
    fun assignPm_shouldReturnUpdatedProject() = runTest {
        val result = repository.assignPm(1L, 2L)

        assertTrue(result.isSuccess)
        assertEquals("PM User", result.getOrNull()?.pmName)
    }

    @Test
    fun assignPm_invalidRole_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val result = repository.assignPm(1L, 99L)

        assertTrue(result.isFailure)
        assertEquals("User must have PM or PMO role", result.exceptionOrNull()?.message)
    }

    @Test
    fun deactivateProject_shouldSucceed() = runTest {
        val result = repository.deactivateProject(1L)

        assertTrue(result.isSuccess)
    }

    @Test
    fun deactivateProject_alreadyInactive_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val result = repository.deactivateProject(1L)

        assertTrue(result.isFailure)
    }
}
