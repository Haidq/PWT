package com.qizhi.pwt.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class EmptyStateType {
    EMPTY_ENTRIES,
    NO_PENDING,
    NO_PROJECTS,
}

internal data class EmptyStateConfig(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val showCta: Boolean,
    val ctaLabel: String,
)

internal fun EmptyStateType.config(): EmptyStateConfig = when (this) {
    EmptyStateType.EMPTY_ENTRIES -> EmptyStateConfig(
        icon = Icons.Default.EventBusy,
        title = "No entries yet",
        description = "No entries logged today. Tap the button below to get started.",
        showCta = true,
        ctaLabel = "Log Time",
    )
    EmptyStateType.NO_PENDING -> EmptyStateConfig(
        icon = Icons.Default.CheckCircle,
        title = "All caught up!",
        description = "No pending approvals.",
        showCta = false,
        ctaLabel = "",
    )
    EmptyStateType.NO_PROJECTS -> EmptyStateConfig(
        icon = Icons.Default.FolderOpen,
        title = "No projects assigned",
        description = "You haven't been assigned to any projects yet.",
        showCta = false,
        ctaLabel = "",
    )
}

/**
 * Centered empty state with icon, title, description, and optional CTA.
 */
@Composable
fun EmptyState(
    type: EmptyStateType,
    modifier: Modifier = Modifier,
    onCtaClick: (() -> Unit)? = null,
) {
    val config = type.config()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = config.icon,
            contentDescription = null, // decorative
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = config.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = config.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        if (config.showCta && onCtaClick != null) {
            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = onCtaClick) {
                Text(text = config.ctaLabel)
            }
        }
    }
}
