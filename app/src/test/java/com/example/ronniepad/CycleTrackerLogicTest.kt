package com.example.ronniepad.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CycleTrackerLogicTest {

    @Test
    fun `cycle tracker starts completely disabled by default`() {
        val state = CycleTrackerState()
        assertFalse(state.isModuleEnabled)
        assertFalse(state.notificationsEnabled)
        assertFalse(state.homeDialoguesEnabled)

        val dialogues = CycleDialogueCatalog.homeDialoguesFor(
            companionId = "jasper",
            state = state,
            userDisplayName = "Ronnie"
        )
        assertTrue(dialogues.isEmpty())
    }

    @Test
    fun `home dialogues stay disabled unless both module and home toggle are on`() {
        val onlyModule = CycleTrackerState(
            isModuleEnabled = true,
            homeDialoguesEnabled = false
        )
        assertTrue(
            CycleDialogueCatalog.homeDialoguesFor("jasper", onlyModule, "Ronnie").isEmpty()
        )

        val bothEnabled = onlyModule.copy(homeDialoguesEnabled = true)
        val lines = CycleDialogueCatalog.homeDialoguesFor("jasper", bothEnabled, "Ronnie")
        assertTrue(lines.isNotEmpty())
    }

    @Test
    fun `cycle day period window and prediction calculate accurately`() {
        val today = LocalDate.of(2026, 5, 10)
        val state = CycleTrackerState(
            isModuleEnabled = true,
            homeDialoguesEnabled = true,
            cycleLengthDays = 28,
            periodDurationDays = 5,
            cycleStarts = listOf(CycleStartEntry("id1", "2026-05-08"))
        )

        assertEquals(3, state.currentCycleDay(today))
        assertTrue(state.isInPeriodWindow(today))
        assertEquals(LocalDate.of(2026, 6, 5), state.predictedNextStart())
    }
}
