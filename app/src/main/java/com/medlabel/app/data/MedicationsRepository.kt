package com.medlabel.app.data

import com.medlabel.app.model.MedicationEntry
import com.medlabel.app.network.MedLabelApi
import com.medlabel.app.network.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface MedicationsRepository {
    fun observeMedications(): Flow<List<MedicationEntry>>
    fun observeTakenIds(): Flow<Set<String>>
    suspend fun refresh()
    suspend fun setTaken(id: String, taken: Boolean)
    suspend fun addMedication(entry: MedicationEntry)
}

class OfflineFirstMedicationsRepository(
    private val api: MedLabelApi,
    private val dao: MedicationsDao,
) : MedicationsRepository {

    override fun observeMedications(): Flow<List<MedicationEntry>> {
        return dao.observeMedications().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeTakenIds(): Flow<Set<String>> {
        return dao.observeTakenIds().map { it.toSet() }
    }

    override suspend fun refresh() {
        val entries = api.searchDrugLabels()
            .results
            .mapIndexed { index, dto -> dto.toDomain(index) }
        dao.upsertMedications(entries.map { it.toEntity() })
    }

    override suspend fun setTaken(id: String, taken: Boolean) {
        if (taken) {
            dao.addTaken(TakenMedicationEntity(id = id))
        } else {
            dao.removeTaken(id = id)
        }
    }

    override suspend fun addMedication(entry: MedicationEntry) {
        dao.upsertMedications(listOf(entry.toEntity()))
    }
}

fun MedicationEntry.toEntity(): MedicationEntity = MedicationEntity(
    id = id,
    medicationName = medicationName,
    dosage = dosage,
    instructions = instructions,
)

fun MedicationEntity.toDomain(): MedicationEntry = MedicationEntry(
    id = id,
    medicationName = medicationName,
    dosage = dosage,
    instructions = instructions,
    syncStatus = "CACHED",
)