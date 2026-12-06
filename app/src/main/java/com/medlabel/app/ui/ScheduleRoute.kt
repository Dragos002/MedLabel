package com.medlabel.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.medlabel.app.data.AppDatabase

@Composable
fun ScheduleRoute(
    onNavigateToScanner: () -> Unit,
    viewModel: ScheduleViewModel = run {
        val context = LocalContext.current.applicationContext
        val db = remember {
            Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "medlabel.db"
            ).build()
        }
        viewModel(factory = ScheduleViewModel.factory(dao = db.medicationsDao()))
    }
) {
    val uiState by viewModel.uiState.collectAsState()

    ScheduleScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::setSearchQuery,
        onPendingOnlyChange = viewModel::setPendingOnly,
        onToggleSortAlphabetically = viewModel::toggleSortAlphabetically,
        onToggleTaken = viewModel::toggleTaken,
        onClearTakenFlags = viewModel::clearTakenFlags,
        onRefresh = viewModel::refresh,
        onNavigateToScanner = onNavigateToScanner
    )
}