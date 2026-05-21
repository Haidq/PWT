package com.qizhi.pwt.data.repository

import com.qizhi.pwt.shared.FakeApiService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ProjectMemberRepositoryTest {

    private lateinit var repository: ProjectMemberRepository
    private lateinit var fakeApiService: FakeApiService

    @Before
    fun setUp() {
        fakeApiService = FakeApiService()
        repository = ProjectMemberRepository(fakeApiService)
    }

    @Test
    fun addMember_shouldSucceed() = runTest {
        val result = repository.addMember(2L, 4L)

        assertTrue(result.isSuccess)
        assertEquals("Team Member", result.getOrNull()?.userName)
    }

    @Test
    fun addMember_onError_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val result = repository.addMember(1L, 4L)

        assertTrue(result.isFailure)
    }

    @Test
    fun removeMember_shouldSucceed() = runTest {
        val result = repository.removeMember(1L, 3L)

        assertTrue(result.isSuccess)
    }

    @Test
    fun removeMember_onError_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val result = repository.removeMember(1L, 3L)

        assertTrue(result.isFailure)
    }

    @Test
    fun getManagedProjects_shouldReturnList() = runTest {
        val result = repository.getManagedProjects()

        assertTrue(result.isSuccess)
        val projects = result.getOrNull()
        assertNotNull(projects)
        assertTrue(projects!!.isNotEmpty())
    }

    @Test
    fun getManagedProjects_onError_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val result = repository.getManagedProjects()

        assertTrue(result.isFailure)
    }

    @Test
    fun getMyProjects_shouldReturnList() = runTest {
        val result = repository.getMyProjects()

        assertTrue(result.isSuccess)
        val projects = result.getOrNull()
        assertNotNull(projects)
        assertTrue(projects!!.isNotEmpty())
    }

    @Test
    fun getMyProjects_onError_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val result = repository.getMyProjects()

        assertTrue(result.isFailure)
    }
}
