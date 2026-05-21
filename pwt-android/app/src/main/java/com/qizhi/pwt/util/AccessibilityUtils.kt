package com.qizhi.pwt.util

import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Enforces 48dp minimum touch target size.
 * Apply to all interactive composables.
 */
fun Modifier.minTouchTarget(): Modifier = this
    .then(
        Modifier.heightIn(min = 48.dp).widthIn(min = 48.dp)
    )

/**
 * Checks whether animations are enabled.
 * Uses system-level accessibility setting to detect reduced motion.
 */
@Composable
fun rememberIsAnimationEnabled(): Boolean {
    val context = LocalContext.current
    return remember {
        val am = context.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE)
            as? AccessibilityManager
        val enabled = am?.isEnabled ?: false
        val motionEnabled = if (enabled) {
            android.provider.Settings.Global.getFloat(
                context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } else 1f
        motionEnabled > 0f
    }
}

/**
 * Checks whether TalkBack / screen reader is currently active.
 */
@Composable
fun rememberIsScreenReaderActive(): Boolean {
    val context = LocalContext.current
    return remember {
        val am = context.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE)
            as? AccessibilityManager
        am?.isTouchExplorationEnabled ?: false
    }
}
