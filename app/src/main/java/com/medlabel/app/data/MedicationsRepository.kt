package com.medlabel.app.data

import com.medlabel.app.model.MedicationEntry
import com.medlabel.app.network.MedLabelApi
import com.medlabel.app.network.toDomain

interface MedicationsRepository {
    suspend fun loadMedications(): List<MedicationEntry>
}

class NetworkMedicationsRepository(
    private val api: MedLabelApi,
) : MedicationsRepository {
    override suspend fun loadMedications(): List<MedicationEntry> {
        return api.searchDrugLabels()
            .results
            .mapIndexed { index, dto -> dto.toDomain(index) }
    }
}