package com.medlabel.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleViewModelTest {

    @Test
    fun initialState_showsSeedItemsWithNoFilterAndDerivedCounts() {
        val vm = ScheduleViewModel()
        val state = vm.uiState.value

        assertEquals(3, state.items.size)
        assertEquals(3, state.visibleItems.size)
        assertEquals("", state.searchQuery)
        assertFalse(state.pendingOnly)
        assertFalse(state.sortAlphabetically)
        assertEquals(2, state.pendingCount)
        assertEquals("3 of 3 shown", state.shownCountLabel)
    }

    @Test
    fun searchQuery_filtersVisibleItemsCaseInsensitively() {
        val vm = ScheduleViewModel()

        vm.setSearchQuery("met")
        val state = vm.uiState.value

        assertEquals(1, state.visibleItems.size)
        assertEquals("Metformin", state.visibleItems.first().medicationName)
        assertEquals("1 of 3 shown", state.shownCountLabel)
        // Source of truth stays intact
        assertEquals(3, state.items.size)
    }

    @Test
    fun pendingOnlyAndSearch_combineAndUpdateShownCount() {
        val vm = ScheduleViewModel()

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
        val vm = ScheduleViewModel()
        val before = vm.uiState.value

        vm.toggleTaken("1")
        val afterToggle = vm.uiState.value

        assertNotSame(before, afterToggle)
        assertFalse(before.items.first { it.id == "1" }.isTaken)
        assertTrue(afterToggle.items.first { it.id == "1" }.isTaken)
        assertEquals(1, afterToggle.pendingCount)

        vm.clearTakenFlags()
        val afterClear = vm.uiState.value

        assertTrue(afterClear.items.none { it.isTaken })
        assertEquals(3, afterClear.pendingCount)
    }

    @Test
    fun sortAlphabetically_ordersVisibleItemsByName() {
        val vm = ScheduleViewModel()

        vm.toggleSortAlphabetically()
        val names = vm.uiState.value.visibleItems.map { it.medicationName }

        assertEquals(listOf("Atorvastatin", "Lisinopril", "Metformin"), names)
    }
}