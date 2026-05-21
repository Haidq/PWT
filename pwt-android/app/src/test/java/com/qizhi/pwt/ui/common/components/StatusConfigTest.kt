package com.qizhi.pwt.ui.common.components

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class EntryStatusConfigTest {

    @Test
    fun submitted_hasCorrectColors() {
        val config = EntryStatus.SUBMITTED.config()
        assertEquals(Color(0xFF9E9E9E), config.color)
        assertEquals("Submitted", config.label)
    }

    @Test
    fun pending_hasCorrectColors() {
        val config = EntryStatus.PENDING.config()
        assertEquals(Color(0xFFF9A825), config.color)
        assertEquals("Pending", config.label)
    }

    @Test
    fun approved_hasCorrectColors() {
        val config = EntryStatus.APPROVED.config()
        assertEquals(Color(0xFF2E7D32), config.color)
        assertEquals("Approved", config.label)
    }

    @Test
    fun rejected_hasCorrectColors() {
        val config = EntryStatus.REJECTED.config()
        assertEquals(Color(0xFFD32F2F), config.color)
        assertEquals("Rejected", config.label)
    }
}
