package com.qizhi.pwt.ui.theme

import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Test

class TypeTest {

    @Test
    fun headlineSmall_hasCorrectWeight() {
        assertEquals(FontWeight.Medium, PwtTypography.headlineSmall.fontWeight)
    }

    @Test
    fun bodyMedium_hasCorrectWeight() {
        assertEquals(FontWeight.Normal, PwtTypography.bodyMedium.fontWeight)
    }

    @Test
    fun labelMedium_hasCorrectWeight() {
        assertEquals(FontWeight.Medium, PwtTypography.labelMedium.fontWeight)
    }

    @Test
    fun labelSmall_hasCorrectSize() {
        assertEquals(11.sp, PwtTypography.labelSmall.fontSize)
    }

    @Test
    fun numericEntryStyle_isSemiBold24sp() {
        assertEquals(FontWeight.SemiBold, NumericEntryStyle.fontWeight)
        assertEquals(24.sp, NumericEntryStyle.fontSize)
    }

    // Helper to create sp values inline
    private val Int.sp get() = androidx.compose.ui.unit.TextUnit(
        value = this.toFloat(),
        type = androidx.compose.ui.unit.TextUnitType.Sp,
    )
}
