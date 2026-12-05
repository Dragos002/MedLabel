package com.medlabel.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ScheduleRoute(
    onNavigateToScanner: () -> Unit,
    viewModel: ScheduleViewModel = viewModel(factory = ScheduleViewModel.factory())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScheduleScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::setSearchQuery,
        onPendingOnlyChange = viewModel::setPendingOnly,
        onToggleSortAlphabetically = viewModel::toggleSortAlphabetically,
        onToggleTaken = viewModel::toggleTaken,
        onClearTakenFlags = viewModel::clearTakenFlags,
        onRetry = viewModel::refresh,
        onNavigateToScanner = onNavigateToScanner
    )
}