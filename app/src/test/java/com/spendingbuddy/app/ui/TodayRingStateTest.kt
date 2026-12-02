package com.spendingbuddy.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class TodayRingStateTest {
    @Test fun countsOnlyImpulseFreeDaysFromMondayThroughToday() {
        assertEquals(3, noImpulseDaysThisWeek(setOf(LocalDate.parse("2026-11-17")), LocalDate.parse("2026-11-19")))
    }
}
