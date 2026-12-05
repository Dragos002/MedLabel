package com.medlabel.app.data

import com.medlabel.app.network.DrugLabelItemDto
import com.medlabel.app.network.DrugLabelResponseDto
import com.medlabel.app.network.MedLabelApi
import com.medlabel.app.network.OpenFdaSectionDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MedicationsRepositoryTest {
    private val sampleItems = listOf(
        DrugLabelItemDto(
            id = "fda-101",
            openFda = OpenFdaSectionDto(
                brandName = listOf("Advil"),
                genericName = listOf("Ibuprofen")
            ),
            dosageAndAdministration = listOf("Take 400 mg every 6 to 8 hours with food."),
            warnings = listOf("Do not exceed 1200 mg in 24 hours.")
        )
    )

    private fun fakeApi(items: List<DrugLabelItemDto> = sampleItems): MedLabelApi =
        object : MedLabelApi {
            override suspend fun searchDrugLabels(
                search: String,
                limit: Int,
            ): DrugLabelResponseDto = DrugLabelResponseDto(results = items)
        }

    @Test
    fun `loadMedications maps openFDA DTOs to domain models`() = runTest {
        val repo = NetworkMedicationsRepository(fakeApi())

        val result = repo.loadMedications()

        assertEquals(1, result.size)
        assertEquals("fda-101", result.first().id)
        assertEquals("Advil", result.first().medicationName)
        assertEquals("Take 400 mg every 6 to 8 hours with food.", result.first().dosage)
        assertEquals("Do not exceed 1200 mg in 24 hours.", result.first().instructions)
    }

    @Test
    fun `loadMedications falls back when openFDA fields are null`() = runTest {
        val sparseItems = listOf(
            DrugLabelItemDto(
                id = null,
                openFda = null,
                dosageAndAdministration = null,
                warnings = null
            )
        )
        val repo = NetworkMedicationsRepository(fakeApi(sparseItems))

        val result = repo.loadMedications()

        assertEquals(1, result.size)
        assertEquals("fda-0", result.first().id)
        assertEquals("Medication #1", result.first().medicationName)
        assertEquals("See label instructions", result.first().dosage)
        assertEquals("Follow label directions", result.first().instructions)
    }
}