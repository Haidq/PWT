package com.qizhi.pwt.data.repository

import com.qizhi.pwt.shared.FakeApiService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TimeEntryRepositoryTest {

    private lateinit var repository: TimeEntryRepository
    private lateinit var fakeApiService: FakeApiService

    @Before
    fun setUp() {
        fakeApiService = FakeApiService()
        repository = TimeEntryRepository(fakeApiService)
    }

    @Test
    fun createTimeEntry_shouldSucceed() = runTest {
        val result = repository.createTimeEntry(
            projectId = 1L,
            entryDate = "2026-05-18",
            durationMinutes = 120,
            note = "Worked on feature"
        )

        assertTrue(result.isSuccess)
        val entry = result.getOrNull()
        assertNotNull(entry)
        assertEquals(1L, entry?.projectId)
        assertEquals(120, entry?.durationMinutes)
        assertEquals("Worked on feature", entry?.note)
        assertEquals("PENDING", entry?.status)
    }

    @Test
    fun createTimeEntry_withoutNote_shouldSucceed() = runTest {
        val result = repository.createTimeEntry(
            projectId = 1L,
            entryDate = "2026-05-18",
            durationMinutes = 60,
            note = null
        )

        assertTrue(result.isSuccess)
        assertNull(result.getOrNull()?.note)
    }

    @Test
    fun createTimeEntry_onError_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val result = repository.createTimeEntry(
            projectId = 1L,
            entryDate = "2026-05-18",
            durationMinutes = 60,
            note = null
        )

        assertTrue(result.isFailure)
    }

    @Test
    fun getTimeEntries_shouldReturnList() = runTest {
        repository.createTimeEntry(1L, "2026-05-18", 60, null)
        repository.createTimeEntry(1L, "2026-05-18", 30, "Quick task")

        val result = repository.getTimeEntries("2026-05-18")

        assertTrue(result.isSuccess)
        val entries = result.getOrNull()
        assertEquals(2, entries?.size)
    }

    @Test
    fun getTimeEntries_byDate_shouldFilterCorrectly() = runTest {
        repository.createTimeEntry(1L, "2026-05-18", 60, null)
        repository.createTimeEntry(1L, "2026-05-19", 120, "Next day")

        val result = repository.getTimeEntries("2026-05-18")

        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
    }

    @Test
    fun getTimeEntries_onError_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val result = repository.getTimeEntries("2026-05-18")

        assertTrue(result.isFailure)
    }
}
