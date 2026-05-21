package com.qizhi.pwt.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ColorTest {

    @Test
    fun primaryLight_isExpectedColor() {
        assertEquals(Color(0xFF1565C0), PrimaryLight)
    }

    @Test
    fun primaryDark_isExpectedColor() {
        assertEquals(Color(0xFF9ECAFF), PrimaryDark)
    }

    @Test
    fun statusColors_areCorrect() {
        assertEquals(Color(0xFF2E7D32), StatusApproved)
        assertEquals(Color(0xFFF9A825), StatusPending)
        assertEquals(Color(0xFFD32F2F), StatusRejected)
        assertEquals(Color(0xFF9E9E9E), StatusSubmitted)
    }

    @Test
    fun lightColorTokens_haveSufficientContrast() {
        // Primary on Primary background
        val primaryContrast = calculateContrastRatio(PrimaryLight, Color.White)
        assert(primaryContrast >= 3.0f) { "Primary on white contrast too low: $primaryContrast" }

        // OnSurface on Surface
        val onSurface = Color(0xFF1A1C1E)
        val surface = Color(0xFFFFFFFF)
        val contrast = calculateContrastRatio(onSurface, surface)
        assert(contrast >= 4.5f) { "OnSurface on Surface contrast too low: $contrast" }
    }

    @Test
    fun darkColorTokens_haveSufficientContrast() {
        // OnSurface on Surface (dark)
        val onSurfaceDark = Color(0xFFE3E2E6)
        val surfaceDark = Color(0xFF2D3033)
        val bodyContrast = calculateContrastRatio(onSurfaceDark, surfaceDark)
        assert(bodyContrast >= 4.5f) { "Dark: OnSurface on Surface contrast too low: $bodyContrast" }

        // Primary on Surface (dark) — large text threshold
        val primaryOnSurface = calculateContrastRatio(PrimaryDark, surfaceDark)
        assert(primaryOnSurface >= 3.0f) { "Dark: Primary on Surface contrast too low: $primaryOnSurface" }
    }

    @Test
    fun statusColors_haveSufficientContrastOnSurfaces() {
        val surfaceLight = Color(0xFFFFFFFF)

        // Approved status on white surface
        val approvedOnWhite = calculateContrastRatio(StatusApproved, surfaceLight)
        assert(approvedOnWhite >= 4.5f) { "StatusApproved on white contrast too low: $approvedOnWhite" }

        // Rejected status on white surface
        val rejectedOnWhite = calculateContrastRatio(StatusRejected, surfaceLight)
        assert(rejectedOnWhite >= 4.5f) { "StatusRejected on white contrast too low: $rejectedOnWhite" }

        // Pending status on white surface (amber needs to be readable)
        val pendingOnWhite = calculateContrastRatio(StatusPending, surfaceLight)
        assert(pendingOnWhite >= 3.0f) { "StatusPending on white contrast too low: $pendingOnWhite" }

        val surfaceDark = Color(0xFF2D3033)
        val approvedOnDark = calculateContrastRatio(StatusApproved, surfaceDark)
        assert(approvedOnDark >= 3.0f) { "StatusApproved on dark surface contrast too low: $approvedOnDark" }
    }

    /** Simple WCAG contrast ratio (luminance-based). */
    private fun calculateContrastRatio(fg: Color, bg: Color): Float {
        val fgLuminance = relativeLuminance(fg)
        val bgLuminance = relativeLuminance(bg)
        val lighter = maxOf(fgLuminance, bgLuminance)
        val darker = minOf(fgLuminance, bgLuminance)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    private fun relativeLuminance(color: Color): Float {
        fun linearize(c: Float): Float {
            val v = c.coerceIn(0f, 1f)
            return if (v <= 0.04045f) v / 12.92f else ((v + 0.055f) / 1.055f).pow(2.4f)
        }
        return 0.2126f * linearize(color.red) +
                0.7152f * linearize(color.green) +
                0.0722f * linearize(color.blue)
    }

    private fun Float.pow(exp: Float): Float {
        var result = 1f
        for (i in 0 until exp.toInt()) result *= this
        return result
    }
}
