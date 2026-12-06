package com.medlabel.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey val id: String,
    val medicationName: String,
    val dosage: String,
    val instructions: String,
)

@Entity(tableName = "taken_medications")
data class TakenMedicationEntity(
    @PrimaryKey val id: String,
)