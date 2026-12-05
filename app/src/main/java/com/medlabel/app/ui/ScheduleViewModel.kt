package com.medlabel.app.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MedicationScheduleItem(
    val id: String,
    val medicationName: String,
    val dosage: String,
    val scheduledTime: String,
    val isTaken: Boolean = false
)

data class ScheduleUiState(
    val items: List<MedicationScheduleItem> = emptyList(),
    val searchQuery: String = "",
    val pendingOnly: Boolean = false,
    val sortAlphabetically: Boolean = false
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

class ScheduleViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        ScheduleUiState(
            items = seedMedications()
        )
    )
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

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

    private fun seedMedications(): List<MedicationScheduleItem> = listOf(
        MedicationScheduleItem("1", "Metformin", "500 mg", "08:00", isTaken = false),
        MedicationScheduleItem("2", "Lisinopril", "10 mg", "09:00", isTaken = true),
        MedicationScheduleItem("3", "Atorvastatin", "20 mg", "20:00", isTaken = false)
    )
}