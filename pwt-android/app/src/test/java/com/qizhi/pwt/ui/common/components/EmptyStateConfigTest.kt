package com.qizhi.pwt.ui.common.components

import org.junit.Assert.assertEquals
import org.junit.Test

class EmptyStateConfigTest {

    @Test
    fun emptyEntries_hasCorrectText() {
        val config = EmptyStateType.EMPTY_ENTRIES.config()
        assertEquals("No entries yet", config.title)
        assertEquals(true, config.showCta)
    }

    @Test
    fun noPending_hasCorrectText() {
        val config = EmptyStateType.NO_PENDING.config()
        assertEquals("All caught up!", config.title)
        assertEquals(false, config.showCta)
    }

    @Test
    fun noProjects_hasCorrectText() {
        val config = EmptyStateType.NO_PROJECTS.config()
        assertEquals("No projects assigned", config.title)
        assertEquals(false, config.showCta)
    }
}
