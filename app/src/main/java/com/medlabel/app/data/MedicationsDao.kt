package com.medlabel.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationsDao {
    @Query("SELECT * FROM medications")
    fun observeMedications(): Flow<List<MedicationEntity>>

    @Upsert
    suspend fun upsertMedications(medications: List<MedicationEntity>)

    @Query("SELECT id FROM taken_medications")
    fun observeTakenIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addTaken(entry: TakenMedicationEntity)

    @Query("DELETE FROM taken_medications WHERE id = :id")
    suspend fun removeTaken(id: String)
}