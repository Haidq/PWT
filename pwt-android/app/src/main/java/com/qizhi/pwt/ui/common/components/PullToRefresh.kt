package com.qizhi.pwt.ui.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Material 3 pull-to-refresh wrapper for list/dashboard screens.
 *
 * @param isRefreshing Whether a refresh is currently in progress.
 * @param onRefresh Callback invoked when the user triggers a refresh.
 * @param modifier Modifier for the container.
 * @param content The scrollable list/dashboard content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PwtPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopStart,
    ) {
        content()
    }
}
