package com.example

import com.example.data.CheckInEntry
import com.example.data.DailyLogEntry
import com.example.data.DateUtils
import com.example.data.GummyPackSize
import com.example.data.HairFallLevel
import com.example.data.JourneyCalculations
import com.example.data.JourneyProfile
import com.example.data.ProductCatalog
import com.example.data.ProductSelection
import com.example.data.ProgressStatus
import com.example.data.SerumSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JourneyCalculationsTest {

    @Test
    fun `serum 25ml warns when ending before day 90`() {
        val profile = JourneyProfile(
            product = ProductSelection.SERUM,
            serumSize = SerumSize.ML_25,
            serumEstimatedDays = 28,
        )
        val supply = JourneyCalculations.calculateSupply(profile, todayDay = 15)
        assertTrue(supply.endsBeforeNinety)
        assertEquals(28, supply.primaryEndDay)
        assertEquals(14, supply.daysLeftFromToday)
        assertNotNull(supply.warningMessage)
    }

    @Test
    fun `gummies 90 pack covers 90 day window without warning`() {
        val profile = JourneyProfile(
            product = ProductSelection.GUMMIES,
            gummyPack = GummyPackSize.PACK_90,
        )
        val supply = JourneyCalculations.calculateSupply(profile, todayDay = 10)
        assertFalse(supply.endsBeforeNinety)
        assertEquals(90, supply.primaryEndDay)
    }

    @Test
    fun `progress status detects improving and too early`() {
        assertEquals(ProgressStatus.TOO_EARLY, JourneyCalculations.calculateProgressStatus(emptyList()))
        val single = listOf(CheckInEntry("1", "2026-01-01", HairFallLevel.HIGH))
        assertEquals(ProgressStatus.TOO_EARLY, JourneyCalculations.calculateProgressStatus(single))

        val improving = listOf(
            CheckInEntry("1", "2026-01-01", HairFallLevel.HIGH),
            CheckInEntry("2", "2026-01-15", HairFallLevel.MEDIUM),
        )
        assertEquals(ProgressStatus.IMPROVING, JourneyCalculations.calculateProgressStatus(improving))
    }

    @Test
    fun `future start date returns non-positive day number and zero streak`() {
        val futureStart = DateUtils.offsetFromTodayIso(3)
        val dayNum = DateUtils.journeyDayNumber(futureStart)
        assertEquals(-2, dayNum)

        val profile = JourneyProfile(startDateIso = futureStart)
        val streak = JourneyCalculations.calculateStreak(profile, mapOf(futureStart to DailyLogEntry(futureStart, true, true)))
        assertEquals(0, streak)
    }

    @Test
    fun `phase mapping covers all 4 phases including post day 90`() {
        assertEquals("Building the habit", ProductCatalog.phaseForDay(1).title)
        assertEquals("Early signs window", ProductCatalog.phaseForDay(45).title)
        assertEquals("Results window", ProductCatalog.phaseForDay(75).title)
        assertEquals("Keep going", ProductCatalog.phaseForDay(105).title)
    }
}
