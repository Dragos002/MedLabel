package com.medlabel.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    uiState: ScheduleUiState,
    onSearchQueryChange: (String) -> Unit,
    onPendingOnlyChange: (Boolean) -> Unit,
    onToggleSortAlphabetically: () -> Unit,
    onToggleTaken: (String) -> Unit,
    onClearTakenFlags: () -> Unit,
    onRefresh: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onSyncNow: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MedLabel - Schedule") },
                actions = {
                    TextButton(
                        onClick = onSyncNow,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Text("Sync")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToScanner,
                icon = { Icon(Icons.Default.Add, contentDescription = "Scan Label") },
                text = { Text("Scan Label") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search medication or dosage") }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = uiState.pendingOnly,
                    onClick = { onPendingOnlyChange(!uiState.pendingOnly) },
                    label = { Text("Pending only") }
                )
                FilterChip(
                    selected = uiState.sortAlphabetically,
                    onClick = onToggleSortAlphabetically,
                    label = { Text("A–Z") }
                )
                TextButton(onClick = onClearTakenFlags) {
                    Text("Reset taken")
                }
            }

            Text(
                text = uiState.shownCountLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when {
                uiState.isLoading && uiState.visibleItems.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.errorMessage != null && uiState.visibleItems.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onRefresh) {
                            Text("Retry")
                        }
                    }
                }

                uiState.visibleItems.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matching medications.\nTap 'Scan Label' to parse a bottle.",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                else -> {
                    if (uiState.errorMessage != null) {
                        Text(
                            text = "${uiState.errorMessage} Showing cached data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.visibleItems, key = { it.id }) { med ->
                            MedicationCard(
                                medication = med,
                                onToggleTaken = { onToggleTaken(med.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MedicationCard(
    medication: MedicationScheduleItem,
    onToggleTaken: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            medication.imageUrl?.takeIf { it.isNotBlank() }?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = medication.medicationName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = medication.medicationName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                AssistChip(
                    onClick = onToggleTaken,
                    label = {
                        Text(
                            text = if (medication.isTaken) "Taken" else "Pending",
                            fontSize = 10.sp
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Dosage: ${medication.dosage}", fontWeight = FontWeight.Medium)
            Text(text = "Scheduled: ${medication.scheduledTime}")
        }
    }
}