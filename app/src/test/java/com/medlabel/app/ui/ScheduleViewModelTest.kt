package com.medlabel.app.ui

import com.medlabel.app.data.MedicationsRepository
import com.medlabel.app.model.MedicationEntry
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private val sampleEntries = listOf(
        MedicationEntry(
            id = "1",
            medicationName = "Metformin",
            dosage = "500 mg",
            instructions = "With meal",
            nextDoseTimestamp = 1_800_000_000_000L,
            frequencyMinutes = 720
        ),
        MedicationEntry(
            id = "2",
            medicationName = "Lisinopril",
            dosage = "10 mg",
            instructions = "Morning",
            nextDoseTimestamp = 1_800_003_600_000L,
            frequencyMinutes = 1440
        ),
        MedicationEntry(
            id = "3",
            medicationName = "Atorvastatin",
            dosage = "20 mg",
            instructions = "Evening",
            nextDoseTimestamp = 1_800_046_800_000L,
            frequencyMinutes = 1440
        )
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun loadedViewModel(
        repo: MedicationsRepository = FakeMedicationsRepository(nextResult = Result.success(sampleEntries))
    ): ScheduleViewModel {
        val vm = ScheduleViewModel(repository = repo, autoRefresh = false)
        vm.refresh()
        dispatcher.scheduler.advanceUntilIdle()
        return vm
    }

    @Test
    fun initialState_showsFetchedItemsWithNoFilterAndDerivedCounts() {
        val vm = loadedViewModel()
        val state = vm.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(3, state.items.size)
        assertEquals(3, state.visibleItems.size)
        assertEquals("", state.searchQuery)
        assertFalse(state.pendingOnly)
        assertFalse(state.sortAlphabetically)
        assertEquals(3, state.pendingCount)
        assertEquals("3 of 3 shown", state.shownCountLabel)
    }

    @Test
    fun searchQuery_filtersVisibleItemsCaseInsensitively() {
        val vm = loadedViewModel()

        vm.setSearchQuery("met")
        val state = vm.uiState.value

        assertEquals(1, state.visibleItems.size)
        assertEquals("Metformin", state.visibleItems.first().medicationName)
        assertEquals("1 of 3 shown", state.shownCountLabel)
        assertEquals(3, state.items.size)
    }

    @Test
    fun pendingOnlyAndSearch_combineAndUpdateShownCount() {
        val vm = loadedViewModel()
        vm.toggleTaken("2")
        dispatcher.scheduler.advanceUntilIdle()

        vm.setPendingOnly(true)
        assertEquals(2, vm.uiState.value.visibleItems.size)
        assertEquals("2 of 3 shown", vm.uiState.value.shownCountLabel)

        vm.setSearchQuery("ator")
        assertEquals(1, vm.uiState.value.visibleItems.size)
        assertEquals("Atorvastatin", vm.uiState.value.visibleItems.first().medicationName)
        assertEquals("1 of 3 shown", vm.uiState.value.shownCountLabel)
    }

    @Test
    fun toggleTakenAndClearTaken_doNotMutatePreviousState() {
        val vm = loadedViewModel()
        val before = vm.uiState.value

        vm.toggleTaken("1")
        dispatcher.scheduler.advanceUntilIdle()
        val afterToggle = vm.uiState.value

        assertNotSame(before, afterToggle)
        assertFalse(before.items.first { it.id == "1" }.isTaken)
        assertTrue(afterToggle.items.first { it.id == "1" }.isTaken)
        assertEquals(2, afterToggle.pendingCount)

        vm.clearTakenFlags()
        dispatcher.scheduler.advanceUntilIdle()
        val afterClear = vm.uiState.value

        assertTrue(afterClear.items.none { it.isTaken })
        assertEquals(3, afterClear.pendingCount)
    }

    @Test
    fun sortAlphabetically_ordersVisibleItemsByName() {
        val vm = loadedViewModel()

        vm.toggleSortAlphabetically()
        val names = vm.uiState.value.visibleItems.map { it.medicationName }

        assertEquals(listOf("Atorvastatin", "Lisinopril", "Metformin"), names)
    }

    @Test
    fun refresh_startsLoadingThenEndsInSuccessWithFetchedItems() = runTest {
        val gate = CompletableDeferred<List<MedicationEntry>>()
        val itemsFlow = MutableStateFlow<List<MedicationEntry>>(emptyList())
        val takenFlow = MutableStateFlow<Set<String>>(emptySet())
        val repo = object : MedicationsRepository {
            override fun observeMedications(): Flow<List<MedicationEntry>> = itemsFlow
            override fun observeTakenIds(): Flow<Set<String>> = takenFlow
            override suspend fun refresh() {
                itemsFlow.value = gate.await()
            }
            override suspend fun setTaken(id: String, taken: Boolean) {
                takenFlow.value = if (taken) takenFlow.value + id else takenFlow.value - id
            }
            override suspend fun addMedication(entry: MedicationEntry) {
                itemsFlow.value = itemsFlow.value + entry
            }
        }
        val vm = ScheduleViewModel(repository = repo, autoRefresh = false)

        vm.refresh()
        dispatcher.scheduler.runCurrent()
        assertTrue(vm.uiState.value.isLoading)
        assertNull(vm.uiState.value.errorMessage)

        gate.complete(sampleEntries)
        dispatcher.scheduler.advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(3, state.items.size)
    }

    @Test
    fun refresh_failingLoadEndsWithErrorMessage() {
        val repo = FakeMedicationsRepository(nextResult = Result.failure(IOException("No network")))
        val vm = ScheduleViewModel(repository = repo, autoRefresh = false)

        vm.refresh()
        dispatcher.scheduler.advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
        assertTrue(state.items.isEmpty())
    }

    @Test
    fun refresh_retryAfterFailureCanSucceed() {
        val repo = FakeMedicationsRepository(nextResult = Result.failure(IOException("Timeout")))
        val vm = ScheduleViewModel(repository = repo, autoRefresh = false)

        vm.refresh()
        dispatcher.scheduler.advanceUntilIdle()
        assertNotNull(vm.uiState.value.errorMessage)

        repo.nextResult = Result.success(sampleEntries)
        vm.refresh()
        dispatcher.scheduler.advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(3, state.items.size)
    }

    @Test
    fun refresh_preservesTakenFlagsAndQuery() {
        val repo = FakeMedicationsRepository(nextResult = Result.success(sampleEntries))
        val vm = loadedViewModel(repo)
        vm.toggleTaken("1")
        vm.setSearchQuery("Met")

        vm.refresh()
        dispatcher.scheduler.advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Met", state.searchQuery)
        assertTrue(state.items.first { it.id == "1" }.isTaken)
    }

    private class FakeMedicationsRepository(
        var nextResult: Result<List<MedicationEntry>> = Result.success(emptyList()),
        initialTakenIds: Set<String> = emptySet(),
        private val refreshGate: CompletableDeferred<Unit>? = null,
    ) : MedicationsRepository {
        private val itemsFlow = MutableStateFlow<List<MedicationEntry>>(emptyList())
        private val takenFlow = MutableStateFlow(initialTakenIds)

        override fun observeMedications(): Flow<List<MedicationEntry>> = itemsFlow

        override fun observeTakenIds(): Flow<Set<String>> = takenFlow

        override suspend fun refresh() {
            refreshGate?.await()
            val result = nextResult
            if (result.isFailure) {
                throw result.exceptionOrNull()!!
            }
            itemsFlow.value = result.getOrThrow()
        }

        override suspend fun setTaken(id: String, taken: Boolean) {
            takenFlow.value = if (taken) takenFlow.value + id else takenFlow.value - id
        }

        override suspend fun addMedication(entry: MedicationEntry) {
            itemsFlow.value = itemsFlow.value + entry
        }
    }
}