package com.medlabel.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.medlabel.app.data.MedicationsRepository
import com.medlabel.app.data.NetworkMedicationsRepository
import com.medlabel.app.network.Network
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedicationScheduleItem(
    val id: String,
    val medicationName: String,
    val dosage: String,
    val scheduledTime: String,
    val isTaken: Boolean = false,
    val imageUrl: String? = null
)

data class ScheduleUiState(
    val items: List<MedicationScheduleItem> = emptyList(),
    val searchQuery: String = "",
    val pendingOnly: Boolean = false,
    val sortAlphabetically: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val visibleItems: List<MedicationScheduleItem>
        get() {
            val filtered = items.filter { item ->
                val matchesPending = !pendingOnly || !item.isTaken
                val matchesQuery = searchQuery.isBlank() ||
                        item.medicationName.contains(searchQuery.trim(), ignoreCase = true) ||
                        item.dosage.contains(searchQuery.trim(), ignoreCase = true)
                matchesPending && matchesQuery
            }
            return if (sortAlphabetically) {
                filtered.sortedBy { it.medicationName.lowercase() }
            } else {
                filtered
            }
        }

    val pendingCount: Int
        get() = items.count { !it.isTaken }

    val shownCountLabel: String
        get() = "${visibleItems.size} of ${items.size} shown"
}

class ScheduleViewModel(
    private val repository: MedicationsRepository,
    autoRefresh: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        if (autoRefresh) {
            refresh()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val fetched = repository.loadMedications()
                _uiState.update { current ->
                    val existingTakenById = current.items.associate { it.id to it.isTaken }
                    val mergedItems = fetched.map { entry ->
                        MedicationScheduleItem(
                            id = entry.id,
                            medicationName = entry.medicationName,
                            dosage = entry.dosage,
                            scheduledTime = formatScheduleTime(entry.nextDoseTimestamp),
                            isTaken = existingTakenById[entry.id] ?: false,
                            imageUrl = entry.labelImagePath
                        )
                    }
                    current.copy(
                        items = mergedItems,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                val friendlyMessage = when (e) {
                    is java.io.IOException -> "No network connection. Tap Retry when back online."
                    is retrofit2.HttpException -> "Server error (${e.code()}). Tap Retry to try again."
                    else -> e.message ?: "Failed to load medications"
                }
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = friendlyMessage
                    )
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { current ->
            current.copy(searchQuery = query)
        }
    }

    fun setPendingOnly(pendingOnly: Boolean) {
        _uiState.update { current ->
            current.copy(pendingOnly = pendingOnly)
        }
    }

    fun toggleSortAlphabetically() {
        _uiState.update { current ->
            current.copy(sortAlphabetically = !current.sortAlphabetically)
        }
    }

    fun toggleTaken(id: String) {
        _uiState.update { current ->
            val updatedItems = current.items.map { item ->
                if (item.id == id) item.copy(isTaken = !item.isTaken) else item
            }
            current.copy(items = updatedItems)
        }
    }

    fun clearTakenFlags() {
        _uiState.update { current ->
            current.copy(
                items = current.items.map { it.copy(isTaken = false) }
            )
        }
    }

    fun addMedication(
        medicationName: String,
        dosage: String,
        scheduledTime: String
    ) {
        _uiState.update { current ->
            val nextId = ((current.items.maxOfOrNull { it.id.toIntOrNull() ?: 0 } ?: 0) + 1).toString()
            val newItem = MedicationScheduleItem(
                id = nextId,
                medicationName = medicationName,
                dosage = dosage,
                scheduledTime = scheduledTime,
                isTaken = false
            )
            current.copy(items = current.items + newItem)
        }
    }

    private fun formatScheduleTime(timestampMillis: Long): String {
        val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        return formatter.format(java.util.Date(timestampMillis))
    }

    companion object {
        fun factory(
            repository: MedicationsRepository = NetworkMedicationsRepository(Network.api),
            autoRefresh: Boolean = true
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ScheduleViewModel(repository = repository, autoRefresh = autoRefresh) as T
            }
        }
    }
}