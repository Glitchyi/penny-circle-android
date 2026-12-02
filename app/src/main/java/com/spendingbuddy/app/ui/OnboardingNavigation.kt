package com.spendingbuddy.app.ui

import com.spendingbuddy.app.Destinations

internal enum class OnboardingFinishAction {
    KeepCurrent,
    ReturnToExistingToday,
    NavigateToToday
}

internal fun onboardingFinishAction(
    currentRoute: String?,
    todayOnBackStack: Boolean
): OnboardingFinishAction = when {
    currentRoute == Destinations.TODAY -> OnboardingFinishAction.KeepCurrent
    todayOnBackStack -> OnboardingFinishAction.ReturnToExistingToday
    else -> OnboardingFinishAction.NavigateToToday
}
