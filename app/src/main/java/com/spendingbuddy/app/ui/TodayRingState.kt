package com.spendingbuddy.app.ui

import com.spendingbuddy.app.Expense
import com.spendingbuddy.app.isImpulse
import com.spendingbuddy.app.weekStart
import java.time.LocalDate

internal fun noImpulseDaysThisWeek(expenses: List<Expense>, today: LocalDate): Int {
    val impulseDates = expenses.asSequence()
        .filter(::isImpulse)
        .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
        .toSet()
    return noImpulseDaysThisWeek(impulseDates, today)
}

internal fun noImpulseDaysThisWeek(impulseDates: Set<LocalDate>, today: LocalDate): Int {
    val start = weekStart(today)
    return (0 until today.dayOfWeek.value).count { start.plusDays(it.toLong()) !in impulseDates }
}
