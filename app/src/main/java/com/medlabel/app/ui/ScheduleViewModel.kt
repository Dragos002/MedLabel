package com.medlabel.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.medlabel.app.data.MedicationsDao
import com.medlabel.app.data.MedicationsRepository
import com.medlabel.app.data.OfflineFirstMedicationsRepository
import com.medlabel.app.model.MedicationEntry
import com.medlabel.app.network.MedLabelApi
import com.medlabel.app.network.Network
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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
        viewModelScope.launch {
            combine(
                repository.observeMedications(),
                repository.observeTakenIds()
            ) { entries, takenIds ->
                entries.map { entry ->
                    MedicationScheduleItem(
                        id = entry.id,
                        medicationName = entry.medicationName,
                        dosage = entry.dosage,
                        scheduledTime = formatScheduleTime(entry.nextDoseTimestamp),
                        isTaken = entry.id in takenIds,
                        imageUrl = entry.labelImagePath
                    )
                }
            }.collect { mappedItems ->
                _uiState.update { current ->
                    current.copy(items = mappedItems)
                }
            }
        }

        if (autoRefresh) {
            refresh()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                repository.refresh()
                _uiState.update { it.copy(isLoading = false, errorMessage = null) }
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
        val currentTaken = _uiState.value.items.firstOrNull { it.id == id }?.isTaken ?: false
        viewModelScope.launch {
            repository.setTaken(id = id, taken = !currentTaken)
        }
    }

    fun clearTakenFlags() {
        val takenIds = _uiState.value.items.filter { it.isTaken }.map { it.id }
        viewModelScope.launch {
            takenIds.forEach { id ->
                repository.setTaken(id = id, taken = false)
            }
        }
    }

    fun addMedication(
        medicationName: String,
        dosage: String,
        scheduledTime: String
    ) {
        viewModelScope.launch {
            val nextId = ((_uiState.value.items.maxOfOrNull { it.id.toIntOrNull() ?: 0 } ?: 0) + 1).toString()
            val entry = MedicationEntry(
                id = nextId,
                medicationName = medicationName,
                dosage = dosage,
                instructions = scheduledTime,
                syncStatus = "LOCAL_ONLY"
            )
            repository.addMedication(entry)
        }
    }

    private fun formatScheduleTime(timestampMillis: Long): String {
        val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        return formatter.format(java.util.Date(timestampMillis))
    }

    companion object {
        fun factory(
            dao: MedicationsDao,
            api: MedLabelApi = Network.api,
            autoRefresh: Boolean = true
        ): ViewModelProvider.Factory {
            val repository: MedicationsRepository = OfflineFirstMedicationsRepository(
                api = api,
                dao = dao
            )
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScheduleViewModel(repository = repository, autoRefresh = autoRefresh) as T
                }
            }
        }
    }
}