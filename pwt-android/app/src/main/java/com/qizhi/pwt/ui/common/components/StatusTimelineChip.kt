package com.qizhi.pwt.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

enum class EntryStatus {
    SUBMITTED,
    PENDING,
    APPROVED,
    REJECTED,
}

internal data class StatusConfig(
    val icon: ImageVector,
    val color: Color,
    val label: String,
)

internal fun EntryStatus.config(): StatusConfig = when (this) {
    EntryStatus.SUBMITTED -> StatusConfig(
        icon = Icons.Default.AccessTime,
        color = Color(0xFF9E9E9E),
        label = "Submitted",
    )
    EntryStatus.PENDING -> StatusConfig(
        icon = Icons.Default.HourglassEmpty,
        color = Color(0xFFF9A825),
        label = "Pending",
    )
    EntryStatus.APPROVED -> StatusConfig(
        icon = Icons.Default.CheckCircle,
        color = Color(0xFF2E7D32),
        label = "Approved",
    )
    EntryStatus.REJECTED -> StatusConfig(
        icon = Icons.Default.Cancel,
        color = Color(0xFFD32F2F),
        label = "Rejected",
    )
}

/**
 * A horizontal stepper showing the audit trail of an entry's lifecycle.
 *
 * Each segment displays an icon + timestamp for a status change.
 * Currently renders a single status step; Phase 2 will chain multiple steps.
 */
@Composable
fun StatusTimelineChip(
    status: EntryStatus,
    timestamp: String,
    modifier: Modifier = Modifier,
    comment: String? = null,
) {
    val config = status.config()

    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = config.icon,
                contentDescription = config.label,
                modifier = Modifier.size(16.dp),
                tint = config.color,
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = config.label,
                style = MaterialTheme.typography.labelSmall,
                color = config.color,
            )
            Text(
                text = timestamp,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (status == EntryStatus.REJECTED && !comment.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = comment,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
