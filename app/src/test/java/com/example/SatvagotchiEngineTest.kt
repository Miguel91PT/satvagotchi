package com.example

import com.example.data.CompanionProfile
import com.example.data.QuotesBank
import com.example.data.SadhanaClock
import com.example.data.SatvagotchiEngine
import com.example.data.SixteenPointsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SatvagotchiEngineTest {

    @Test
    fun cleanUndoReversesVitalityAndRadiusWithoutFarming() {
        val start = CompanionProfile(
            userId = "u1",
            physicalVitality = 60,
            psychicVitality = 60,
            spiritualVitality = 60,
            orbitalRadius = 80,
            dayStartPhysical = 60,
            dayStartPsychic = 60,
            dayStartSpiritual = 60,
            dayStartOrbitalRadius = 80,
            dayStartSadhanas = 4,
            sadhanasInCurrentLife = 4,
            closestRadiusInCurrentLife = 80
        )

        val checked = SatvagotchiEngine.recalculateToday(
            start.copy(morningSadhanaDone = true, fullBathDone = true, csdkKiirtanaDone = true)
        )
        assertTrue(checked.spiritualVitality > 60)
        assertTrue(checked.physicalVitality > 60)
        assertTrue(checked.orbitalRadius < 80)
        assertEquals(5, checked.sadhanasInCurrentLife)

        // Toggling everything back OFF cleanly restores exact baseline with zero farmed points
        val undone = SatvagotchiEngine.recalculateToday(
            checked.copy(morningSadhanaDone = false, fullBathDone = false, csdkKiirtanaDone = false)
        )
        assertEquals(60, undone.physicalVitality)
        assertEquals(60, undone.psychicVitality)
        assertEquals(60, undone.spiritualVitality)
        assertEquals(80, undone.orbitalRadius)
        assertEquals(4, undone.sadhanasInCurrentLife)
    }

    @Test
    fun missedDaysDecayBy18PerDayAndTriggerRebirthAfter6Days() {
        val fullHealth = CompanionProfile(
            userId = "u1",
            physicalVitality = 100,
            psychicVitality = 100,
            spiritualVitality = 100,
            orbitalRadius = 50,
            lastActiveDayKey = "2026-12-01"
        )

        // 5 completely missed days -> 100 - 90 = 10 (not yet rebirth)
        val after5 = SatvagotchiEngine.applyBrahmaMuhurtaRollover(fullHealth, "2026-12-06")
        assertEquals(10, after5.physicalVitality)
        assertEquals(10, after5.psychicVitality)
        assertEquals(10, after5.spiritualVitality)
        assertFalse(after5.rebirthPending)

        // 6 completely missed days -> 0 across all 3 meters -> triggers Rebirth
        val after6 = SatvagotchiEngine.applyBrahmaMuhurtaRollover(fullHealth, "2026-12-07")
        assertEquals(0, after6.physicalVitality)
        assertEquals(0, after6.psychicVitality)
        assertEquals(0, after6.spiritualVitality)
        assertTrue(after6.rebirthPending)
    }

    @Test
    fun partialEffortReducesDecayAndPreservesStreak() {
        val partialDay = CompanionProfile(
            userId = "u1",
            physicalVitality = 80,
            psychicVitality = 80,
            spiritualVitality = 80,
            currentStreak = 3,
            morningSadhanaDone = true, // 1 practice done (partial effort)
            lastActiveDayKey = "2026-12-10"
        )
        val nextDay = SatvagotchiEngine.applyBrahmaMuhurtaRollover(partialDay, "2026-12-11")
        // Only -5 gentle drift instead of -18, and streak increments to 4
        assertEquals(75, nextDay.physicalVitality)
        assertEquals(4, nextDay.currentStreak)
        assertFalse(nextDay.morningSadhanaDone)
    }

    @Test
    fun all32QuotesAndAll16PointsArePresent() {
        assertEquals(32, QuotesBank.allQuotes.size)
        assertEquals(16, SixteenPointsCatalog.allPoints.size)
        assertEquals(14, SixteenPointsCatalog.visiblePoints(includeMalePoints = false).size)
        assertEquals(16, SixteenPointsCatalog.visiblePoints(includeMalePoints = true).size)
    }

    @Test
    fun isoWeekKeyAndLunarHintWorkAcrossApi24() {
        val week = SadhanaClock.currentIsoWeekKey()
        assertTrue(week.matches(Regex("^\\d{4}-W\\d{2}$")))
        val hint = SadhanaClock.computeLunarHint(includePurnimaAmavasya = true)
        assertTrue(hint.lunarDay in 1..30)
        assertTrue(hint.title.isNotBlank())
    }
}
