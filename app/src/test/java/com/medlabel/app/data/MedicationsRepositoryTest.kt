package com.medlabel.app.data

import com.medlabel.app.model.MedicationEntry
import com.medlabel.app.network.DrugLabelItemDto
import com.medlabel.app.network.DrugLabelResponseDto
import com.medlabel.app.network.MedLabelApi
import com.medlabel.app.network.OpenFdaSectionDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeMedicationsDao : MedicationsDao {
    private val medications = MutableStateFlow<List<MedicationEntity>>(emptyList())
    private val takenIds = MutableStateFlow<Set<String>>(emptySet())

    override fun observeMedications(): Flow<List<MedicationEntity>> = medications

    override suspend fun upsertMedications(items: List<MedicationEntity>) {
        val currentById = medications.value.associateBy { it.id }.toMutableMap()
        items.forEach { currentById[it.id] = it }
        medications.value = currentById.values.toList()
    }

    override fun observeTakenIds(): Flow<List<String>> = takenIds.map { it.toList() }

    override suspend fun addTaken(entry: TakenMedicationEntity) {
        takenIds.value = takenIds.value + entry.id
    }

    override suspend fun removeTaken(id: String) {
        takenIds.value = takenIds.value - id
    }
}

private class FakeMedLabelApi(
    private val response: DrugLabelResponseDto = DrugLabelResponseDto(results = emptyList()),
    private val error: Throwable? = null,
) : MedLabelApi {
    override suspend fun searchDrugLabels(search: String, limit: Int): DrugLabelResponseDto {
        error?.let { throw it }
        return response
    }
}

class MedicationsRepositoryTest {

    @Test
    fun refresh_fetches_and_maps_into_dao_observable_flow() = runTest {
        val api = FakeMedLabelApi(
            response = DrugLabelResponseDto(
                results = listOf(
                    DrugLabelItemDto(
                        openFda = OpenFdaSectionDto(brandName = listOf("Amoxicillin")),
                        dosageAndAdministration = listOf("500 mg every 8 hours")
                    )
                )
            )
        )
        val dao = FakeMedicationsDao()
        val repo = OfflineFirstMedicationsRepository(api = api, dao = dao)

        repo.refresh()
        val loaded = repo.observeMedications().first()

        assertEquals(1, loaded.size)
        assertEquals("fda-0", loaded[0].id)
        assertEquals("Amoxicillin", loaded[0].medicationName)
        assertEquals("500 mg every 8 hours", loaded[0].dosage)
    }

    @Test
    fun setTaken_persists_and_clears_taken_ids() = runTest {
        val repo = OfflineFirstMedicationsRepository(
            api = FakeMedLabelApi(),
            dao = FakeMedicationsDao()
        )

        repo.setTaken("med-1", true)
        assertTrue("med-1" in repo.observeTakenIds().first())

        repo.setTaken("med-1", false)
        assertTrue("med-1" !in repo.observeTakenIds().first())
    }

    @Test
    fun addMedication_writes_entry_to_dao_flow() = runTest {
        val repo = OfflineFirstMedicationsRepository(
            api = FakeMedLabelApi(),
            dao = FakeMedicationsDao()
        )
        val entry = MedicationEntry(
            id = "42",
            medicationName = "Ibuprofen",
            dosage = "200 mg",
            instructions = "After food"
        )

        repo.addMedication(entry)
        val loaded = repo.observeMedications().first()

        assertEquals(1, loaded.size)
        assertEquals("Ibuprofen", loaded.first().medicationName)
    }
}