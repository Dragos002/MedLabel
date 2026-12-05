package com.medlabel.app.network

import com.medlabel.app.model.MedicationEntry
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DrugLabelResponseDto(
    val results: List<DrugLabelItemDto> = emptyList(),
)

@Serializable
data class OpenFdaSectionDto(
    @SerialName("brand_name") val brandName: List<String>? = null,
    @SerialName("generic_name") val genericName: List<String>? = null,
)

@Serializable
data class DrugLabelItemDto(
    val id: String? = null,
    @SerialName("openfda") val openFda: OpenFdaSectionDto? = null,
    @SerialName("dosage_and_administration") val dosageAndAdministration: List<String>? = null,
    val warnings: List<String>? = null,
)

fun DrugLabelItemDto.toDomain(index: Int): MedicationEntry {
    val resolvedName = openFda?.brandName?.firstOrNull()
        ?: openFda?.genericName?.firstOrNull()
        ?: "Medication #${index + 1}"
    val resolvedDosage = dosageAndAdministration?.firstOrNull()
        ?.take(120)
        ?.replace("\n", " ")
        ?: "See label instructions"
    val resolvedInstructions = warnings?.firstOrNull()
        ?.take(180)
        ?.replace("\n", " ")
        ?: "Follow label directions"

    return MedicationEntry(
        id = id ?: "fda-$index",
        medicationName = resolvedName,
        dosage = resolvedDosage,
        instructions = resolvedInstructions,
        syncStatus = "SYNCED",
    )
}