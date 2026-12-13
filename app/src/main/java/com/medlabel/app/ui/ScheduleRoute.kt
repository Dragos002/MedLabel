package com.medlabel.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medlabel.app.Graph
import com.medlabel.app.RequestNotificationPermission
import com.medlabel.app.work.Sync

@Composable
fun ScheduleRoute(
    onNavigateToScanner: () -> Unit,
    viewModel: ScheduleViewModel = viewModel(
        factory = ScheduleViewModel.factory(dao = Graph.database.medicationsDao())
    )
) {
    RequestNotificationPermission()
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    ScheduleScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::setSearchQuery,
        onPendingOnlyChange = viewModel::setPendingOnly,
        onToggleSortAlphabetically = viewModel::toggleSortAlphabetically,
        onToggleTaken = viewModel::toggleTaken,
        onClearTakenFlags = viewModel::clearTakenFlags,
        onRefresh = viewModel::refresh,
        onSyncNow = { Sync.syncNow(context) },
        onNavigateToScanner = onNavigateToScanner
    )
}