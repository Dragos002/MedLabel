package com.medlabel.app.work

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.medlabel.app.Graph
import com.medlabel.app.data.AppDatabase
import com.medlabel.app.data.MedicationsRepository
import com.medlabel.app.data.OfflineFirstMedicationsRepository
import com.medlabel.app.network.DrugLabelItemDto
import com.medlabel.app.network.DrugLabelResponseDto
import com.medlabel.app.network.MedLabelApi
import com.medlabel.app.network.OpenFdaSectionDto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

private class FakeWorkerApi(
    private val response: DrugLabelResponseDto = DrugLabelResponseDto(),
    private val error: Throwable? = null,
) : MedLabelApi {
    override suspend fun searchDrugLabels(search: String, limit: Int): DrugLabelResponseDto {
        error?.let { throw it }
        return response
    }
}

@RunWith(AndroidJUnit4::class)
class RefreshWorkerTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private var originalRepository: MedicationsRepository? = null

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        originalRepository = runCatching { Graph.repository }.getOrNull()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
        originalRepository?.let { Graph.repository = it }
    }

    @Test
    fun a_successful_sync_writes_to_the_database_and_returns_success() = runTest {
        val fakeApi = FakeWorkerApi(
            response = DrugLabelResponseDto(
                results = listOf(
                    DrugLabelItemDto(
                        id = "sync-1",
                        openFda = OpenFdaSectionDto(brandName = listOf("Lisinopril")),
                        dosageAndAdministration = listOf("10 mg once daily")
                    )
                )
            )
        )
        Graph.repository = OfflineFirstMedicationsRepository(
            api = fakeApi,
            dao = db.medicationsDao()
        )

        val worker = TestListenableWorkerBuilder<RefreshWorker>(context).build()
        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        val stored = db.medicationsDao().observeMedications().first()
        assertEquals(1, stored.size)
        assertEquals("Lisinopril", stored.first().medicationName)
    }

    @Test
    fun a_failing_sync_asks_for_retry() = runTest {
        Graph.repository = OfflineFirstMedicationsRepository(
            api = FakeWorkerApi(error = IOException("No network")),
            dao = db.medicationsDao()
        )

        val worker = TestListenableWorkerBuilder<RefreshWorker>(context).build()
        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.retry(), result)
    }
}