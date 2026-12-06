package com.medlabel.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MedicationsDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: MedicationsDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.medicationsDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun upserting_medications_makes_them_observable() = runTest {
        val initial = listOf(
            MedicationEntity(id = "1", medicationName = "Metformin", dosage = "500 mg", instructions = "With meal")
        )
        dao.upsertMedications(initial)

        val firstRead = dao.observeMedications().first()
        assertEquals(1, firstRead.size)
        assertEquals("Metformin", firstRead.first().medicationName)

        val updated = listOf(
            MedicationEntity(id = "1", medicationName = "Metformin XR", dosage = "750 mg", instructions = "With dinner")
        )
        dao.upsertMedications(updated)

        val secondRead = dao.observeMedications().first()
        assertEquals(1, secondRead.size)
        assertEquals("Metformin XR", secondRead.first().medicationName)
        assertEquals("750 mg", secondRead.first().dosage)
    }

    @Test
    fun taken_ids_can_be_added_and_removed() = runTest {
        dao.addTaken(TakenMedicationEntity(id = "1"))
        dao.addTaken(TakenMedicationEntity(id = "1"))
        assertEquals(listOf("1"), dao.observeTakenIds().first())

        dao.removeTaken("1")
        assertTrue(dao.observeTakenIds().first().isEmpty())
        assertFalse("1" in dao.observeTakenIds().first())
    }
}