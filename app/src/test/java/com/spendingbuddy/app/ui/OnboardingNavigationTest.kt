package com.spendingbuddy.app.ui

import com.spendingbuddy.app.Destinations
import org.junit.Assert.assertEquals
import org.junit.Test

class OnboardingNavigationTest {
    @Test
    fun keepsTodayWhenItIsAlreadyCurrent() {
        assertEquals(
            OnboardingFinishAction.KeepCurrent,
            onboardingFinishAction(Destinations.TODAY, todayOnBackStack = true)
        )
    }

    @Test
    fun returnsToExistingTodayInsteadOfPushingADuplicate() {
        assertEquals(
            OnboardingFinishAction.ReturnToExistingToday,
            onboardingFinishAction("onboarding", todayOnBackStack = true)
        )
    }

    @Test
    fun createsTodayWhenOnboardingIsTheOnlyEntry() {
        assertEquals(
            OnboardingFinishAction.NavigateToToday,
            onboardingFinishAction("onboarding", todayOnBackStack = false)
        )
    }
}
