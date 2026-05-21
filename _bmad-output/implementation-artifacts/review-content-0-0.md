# Review Content: Story 0.0 Design System Foundation

## Files Created

### 1. Color.kt (ui/theme/Color.kt)
```kotlin
package com.qizhi.pwt.ui.theme

import androidx.compose.ui.graphics.Color

val PrimaryLight = Color(0xFF1565C0)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFD1E4FF)
val OnPrimaryContainerLight = Color(0xFF001D36)

val PrimaryDark = Color(0xFF9ECAFF)
val OnPrimaryDark = Color(0xFF1A1C1E)
val PrimaryContainerDark = Color(0xFF00438C)
val OnPrimaryContainerDark = Color(0xFFD1E4FF)

val SecondaryLight = Color(0xFF546E7A)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryDark = Color(0xFFAEC1CC)
val OnSecondaryDark = Color(0xFF1A1C1E)

val BackgroundLight = Color(0xFFF8F9FA)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF1A1C1E)
val SurfaceVariantLight = Color(0xFFE7EBEE)
val OnSurfaceVariantLight = Color(0xFF1A1C1E)
val OutlineLight = Color(0xFF72787E)

val BackgroundDark = Color(0xFF1A1C1E)
val SurfaceDark = Color(0xFF2D3033)
val OnSurfaceDark = Color(0xFFE3E2E6)
val SurfaceVariantDark = Color(0xFF42474A)
val OnSurfaceVariantDark = Color(0xFFC4C6C9)
val OutlineDark = Color(0xFF8E9296)

val StatusApproved = Color(0xFF2E7D32)
val StatusPending = Color(0xFFF9A825)
val StatusRejected = Color(0xFFD32F2F)
val StatusSubmitted = Color(0xFF9E9E9E)
```

### 2. Type.kt (ui/theme/Type.kt)
```kotlin
package com.qizhi.pwt.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PwtTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 20.sp, lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 16.sp, lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 16.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 20.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 16.sp,
    ),
)

val NumericEntryStyle = TextStyle(
    fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
    fontSize = 24.sp, lineHeight = 32.sp,
)
```

### 3. Theme.kt (ui/theme/Theme.kt)
```kotlin
package com.qizhi.pwt.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight, onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight, onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight, onSecondary = OnSecondaryLight,
    background = BackgroundLight, surface = SurfaceLight,
    onSurface = OnSurfaceLight, surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight, outline = OutlineLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark, onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark, onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark, onSecondary = OnSecondaryDark,
    background = BackgroundDark, surface = SurfaceDark,
    onSurface = OnSurfaceDark, surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark, outline = OutlineDark,
)

@Composable
fun PwtTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PwtTypography,
        shapes = PwtShapes,
        content = content,
    )
}
```

### 4. Shape.kt (ui/theme/Shape.kt)
```kotlin
package com.qizhi.pwt.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val PwtShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)
```

### 5. StatusCard.kt (ui/common/components/StatusCard.kt)
```kotlin
package com.qizhi.pwt.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun StatusCard(
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Card(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = modifier.height(IntrinsicSize.Min),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(borderColor))
            Box(
                modifier = Modifier.weight(1f).padding(16.dp),
                contentAlignment = Alignment.TopStart,
            ) { content() }
        }
    }
}
```

### 6. EmptyState.kt (ui/common/components/EmptyState.kt)
```kotlin
package com.qizhi.pwt.ui.common.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class EmptyStateType { EMPTY_ENTRIES, NO_PENDING, NO_PROJECTS }

private data class EmptyStateConfig(
    val icon: ImageVector, val title: String, val description: String,
    val showCta: Boolean, val ctaLabel: String,
)

private fun EmptyStateType.config(): EmptyStateConfig = when (this) {
    EmptyStateType.EMPTY_ENTRIES -> EmptyStateConfig(
        icon = Icons.Default.EventBusy, title = "No entries yet",
        description = "No entries logged today. Tap the button below to get started.",
        showCta = true, ctaLabel = "Log Time",
    )
    EmptyStateType.NO_PENDING -> EmptyStateConfig(
        icon = Icons.Default.CheckCircle, title = "All caught up!",
        description = "No pending approvals.", showCta = false, ctaLabel = "",
    )
    EmptyStateType.NO_PROJECTS -> EmptyStateConfig(
        icon = Icons.Default.FolderOpen, title = "No projects assigned",
        description = "You haven't been assigned to any projects yet.",
        showCta = false, ctaLabel = "",
    )
}

@Composable
fun EmptyState(
    type: EmptyStateType, modifier: Modifier = Modifier,
    onCtaClick: (() -> Unit)? = null,
) {
    val config = type.config()
    Column(
        modifier = modifier.fillMaxWidth().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = config.icon, contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = config.title, style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = config.description, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (config.showCta && onCtaClick != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onCtaClick) { Text(text = config.ctaLabel) }
        }
    }
}
```

### 7. StatusTimelineChip.kt (ui/common/components/StatusTimelineChip.kt)
```kotlin
package com.qizhi.pwt.ui.common.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

enum class EntryStatus { SUBMITTED, PENDING, APPROVED, REJECTED }

private data class StatusConfig(
    val icon: ImageVector, val color: Color, val label: String,
)

private fun EntryStatus.config(): StatusConfig = when (this) {
    EntryStatus.SUBMITTED -> StatusConfig(Icons.Default.AccessTime, Color(0xFF9E9E9E), "Submitted")
    EntryStatus.PENDING -> StatusConfig(Icons.Default.HourglassEmpty, Color(0xFFF9A825), "Pending")
    EntryStatus.APPROVED -> StatusConfig(Icons.Default.CheckCircle, Color(0xFF2E7D32), "Approved")
    EntryStatus.REJECTED -> StatusConfig(Icons.Default.Cancel, Color(0xFFD32F2F), "Rejected")
}

@Composable
fun StatusTimelineChip(
    status: EntryStatus, timestamp: String, modifier: Modifier = Modifier,
    comment: String? = null,
) {
    val config = status.config()
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(imageVector = config.icon, contentDescription = config.label,
                modifier = Modifier.size(16.dp), tint = config.color)
            Spacer(modifier = Modifier.width(2.dp))
            Text(text = config.label, style = MaterialTheme.typography.labelSmall, color = config.color)
            Text(text = timestamp, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (status == EntryStatus.REJECTED && !comment.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = comment, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
```

### 8. FeedbackComponents.kt (ui/common/components/FeedbackComponents.kt)
```kotlin
package com.qizhi.pwt.ui.common.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign

@Composable
fun SuccessSnackbar(message: String, modifier: Modifier = Modifier) {
    Snackbar(modifier = modifier, containerColor = Color(0xFF2E7D32), contentColor = Color.White) {
        Text(text = "✅ $message")
    }
}

@Composable
fun ErrorSnackbar(message: String, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Snackbar(
        modifier = modifier, containerColor = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError,
        action = if (onRetry != null) {
            { TextButton(onClick = onRetry) { Text("Retry", color = MaterialTheme.colorScheme.onError) } }
        } else null,
    ) { Text(text = "❌ $message") }
}

@Composable
fun InfoSnackbar(message: String, modifier: Modifier = Modifier) {
    Snackbar(modifier = modifier, containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant) {
        Text(text = message)
    }
}

@Composable
fun ConfirmationDialog(title: String, message: String, confirmLabel: String,
                       onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.headlineSmall) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm, colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.error)) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun InlineError(message: String, modifier: Modifier = Modifier) {
    Text(text = message, modifier = modifier, style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Start)
}
```

### 9. PullToRefresh.kt (ui/common/components/PullToRefresh.kt)
```kotlin
package com.qizhi.pwt.ui.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PwtPullToRefresh(
    isRefreshing: Boolean, onRefresh: () -> Unit,
    modifier: Modifier = Modifier, content: @Composable () -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing, onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopStart,
    ) { content() }
}
```

### 10. AccessibilityUtils.kt (util/AccessibilityUtils.kt)
```kotlin
package com.qizhi.pwt.util

import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

fun Modifier.minTouchTarget(): Modifier = this
    .then(Modifier.heightIn(min = 48.dp).widthIn(min = 48.dp))

@Composable
fun rememberIsAnimationEnabled(): Boolean {
    val context = LocalContext.current
    return remember {
        try {
            android.provider.Settings.Global.getFloat(
                context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
            ) > 0f
        } catch (_: SecurityException) { true }
    }
}

@Composable
fun rememberIsScreenReaderActive(): Boolean {
    val context = LocalContext.current
    return remember {
        val am = context.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        am?.isTouchExplorationEnabled ?: false
    }
}
```

### 11. ColorTest.kt (test/ui/theme/ColorTest.kt)
```kotlin
package com.qizhi.pwt.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class ColorTest {
    @Test
    fun primaryLight_isCorrect() { assertEquals(Color(0xFF1565C0), PrimaryLight) }

    @Test
    fun primaryContainerLight_isCorrect() { assertEquals(Color(0xFFD1E4FF), PrimaryContainerLight) }

    @Test
    fun statusApproved_isCorrect() { assertEquals(Color(0xFF2E7D32), StatusApproved) }

    @Test
    fun statusPending_isCorrect() { assertEquals(Color(0xFFF9A825), StatusPending) }

    @Test
    fun statusRejected_isCorrect() { assertEquals(Color(0xFFD32F2F), StatusRejected) }

    @Test
    fun primaryOnWhite_contrastRatio_meetsAA() {
        val ratio = contrastRatio(PrimaryLight, Color.White)
        assertTrue("Primary on white ratio $ratio < 4.5", ratio >= 4.5)
    }

    @Test
    fun onSurfaceOnSurface_contrastRatio_meetsAA() {
        val ratio = contrastRatio(OnSurfaceLight, SurfaceLight)
        assertTrue("OnSurface on Surface ratio $ratio < 4.5", ratio >= 4.5)
    }

    private fun contrastRatio(c1: Color, c2: Color): Double {
        val l1 = relativeLuminance(c1); val l2 = relativeLuminance(c2)
        val lighter = maxOf(l1, l2); val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(c: Color): Double {
        fun linearize(ch: Float): Double = if (ch <= 0.04045f) (ch / 12.92).toDouble()
            else Math.pow(((ch + 0.055f) / 1.055f).toDouble(), 2.4)
        val r = linearize(c.red); val g = linearize(c.green); val b = linearize(c.blue)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }
}
```

### 12. TypeTest.kt (test/ui/theme/TypeTest.kt)
```kotlin
package com.qizhi.pwt.ui.theme

import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Test

class TypeTest {
    @Test fun headlineSmall_hasCorrectWeight() { assertEquals(FontWeight.Medium, PwtTypography.headlineSmall.fontWeight) }
    @Test fun bodyMedium_hasCorrectWeight() { assertEquals(FontWeight.Normal, PwtTypography.bodyMedium.fontWeight) }
    @Test fun labelMedium_hasCorrectWeight() { assertEquals(FontWeight.Medium, PwtTypography.labelMedium.fontWeight) }
    @Test fun labelSmall_hasCorrectSize() { assertEquals(11.sp, PwtTypography.labelSmall.fontSize) }
    @Test fun numericEntryStyle_isSemiBold24sp() {
        assertEquals(FontWeight.SemiBold, NumericEntryStyle.fontWeight)
        assertEquals(24.sp, NumericEntryStyle.fontSize)
    }
    private val Int.sp get() = androidx.compose.ui.unit.TextUnit(
        value = this.toFloat(), type = androidx.compose.ui.unit.TextUnitType.Sp)
}
```

### 13. StatusConfigTest.kt (test/ui/common/components/StatusConfigTest.kt)
```kotlin
package com.qizhi.pwt.ui.common.components

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class EntryStatusConfigTest {
    @Test fun submitted_hasCorrectColors() {
        val config = EntryStatus.SUBMITTED.config()
        assertEquals(Color(0xFF9E9E9E), config.color); assertEquals("Submitted", config.label)
    }
    @Test fun pending_hasCorrectColors() {
        val config = EntryStatus.PENDING.config()
        assertEquals(Color(0xFFF9A825), config.color); assertEquals("Pending", config.label)
    }
    @Test fun approved_hasCorrectColors() {
        val config = EntryStatus.APPROVED.config()
        assertEquals(Color(0xFF2E7D32), config.color); assertEquals("Approved", config.label)
    }
    @Test fun rejected_hasCorrectColors() {
        val config = EntryStatus.REJECTED.config()
        assertEquals(Color(0xFFD32F2F), config.color); assertEquals("Rejected", config.label)
    }
}
```

### 14. EmptyStateConfigTest.kt (test/ui/common/components/EmptyStateConfigTest.kt)
```kotlin
package com.qizhi.pwt.ui.common.components

import org.junit.Assert.assertEquals
import org.junit.Test

class EmptyStateConfigTest {
    @Test fun emptyEntries_hasCorrectText() {
        val config = EmptyStateType.EMPTY_ENTRIES.config()
        assertEquals("No entries yet", config.title); assertEquals(true, config.showCta)
    }
    @Test fun noPending_hasCorrectText() {
        val config = EmptyStateType.NO_PENDING.config()
        assertEquals("All caught up!", config.title); assertEquals(false, config.showCta)
    }
    @Test fun noProjects_hasCorrectText() {
        val config = EmptyStateType.NO_PROJECTS.config()
        assertEquals("No projects assigned", config.title); assertEquals(false, config.showCta)
    }
}
```

### 15. Build Configuration

**build.gradle.kts (root):** Plugins: AGP 8.7.3, Kotlin 2.1.0, Hilt 2.51.1, KSP apply false. `repositories { mavenCentral(); google() }`

**settings.gradle.kts:** Plugin management with repos (google, mavenCentral, gradlePluginPortal). `dependencyResolutionManagement { repositories { mavenCentral(); google() } }`. Includes `:app`.

**gradle/libs.versions.toml:** compose-bom = "2026.04.01", material3 = "1.4.0", hilt = "2.51.1", hilt-navigation-compose = "1.2.0", retrofit = "2.11.0", okhttp = "4.12.0", lifecycle = "2.8.7", navigation-compose = "2.8.5", activity-compose = "1.9.3", core-ktx = "1.15.0", junit = "4.13.2"

**app/build.gradle.kts:** namespace "com.qizhi.pwt", compileSdk=35, minSdk=26, targetSdk=35. Compose enabled. Dependencies: compose-bom platform, Material3, activity-compose, navigation-compose, lifecycle-runtime-compose, hilt, hilt-navigation-compose, retrofit, okhttp. Test: junit.

### 16. Android Configuration

**AndroidManifest.xml:** INTERNET + POST_NOTIFICATIONS permissions. Application with `android:theme="@style/Theme.PWT"`. Activity `.MainActivity` with intent-filter for deep link `pwt://time-entry`.

**strings.xml:** app_name = "PWT"

**themes.xml:** Theme.PWT parent = `android:Theme.Material.Light.NoActionBar`

### 17. PwtApplication.kt
```kotlin
package com.qizhi.pwt

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PwtApplication : Application()
```

### 18. MainActivity.kt
```kotlin
package com.qizhi.pwt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.qizhi.pwt.ui.theme.PwtTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PwtTheme { } }
    }
}
```
