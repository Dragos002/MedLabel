package com.medlabel.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medlabel.app.model.MedicationEntry

@Composable
fun ScheduleRoute(
    onNavigateToScanner: () -> Unit,
    viewModel: ScheduleViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScheduleScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::setSearchQuery,
        onPendingOnlyChange = viewModel::setPendingOnly,
        onToggleSortAlphabetically = viewModel::toggleSortAlphabetically,
        onToggleTaken = viewModel::toggleTaken,
        onClearTakenFlags = viewModel::clearTakenFlags,
        onNavigateToScanner = onNavigateToScanner
    )
}