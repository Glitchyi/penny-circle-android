package com.spendingbuddy.app

import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class DailyPolicy(val base: Long, val deduct: Boolean)

data class DailyCredit(val base: Long, val deduction: Long, val rollover: Long) {
    val limit = base - deduction + rollover
    fun transferable(spent: Long): Long =
        (limit - spent.coerceAtLeast(0)).coerceIn(0, base - deduction)
}

/** Only a completed source day can contribute rollover. Reopening or undoing a purchase
 * therefore updates both balances without creating a transaction or counting a payment twice. */
class DailyCredits(state: BuddyState) {
    private val policies = java.util.TreeMap(state.dailyPolicies)
    private val fallback = DailyPolicy(policies.values.firstOrNull()?.base ?: state.dailyLimitPaise, false)
    private val adjustments = mutableMapOf<LocalDate, DailyCredit>()

    init {
        val completed = state.checkIns.mapTo(hashSetOf()) { it.date }
        val expenses = state.expenses.groupBy { it.date }
        val sources = (expenses.keys + state.approvedRollovers.keys).sorted()
        for (key in sources) {
            val date = runCatching { LocalDate.parse(key) }.getOrNull() ?: continue
            if (date == LocalDate.MAX) continue
            val next = date.plusDays(1)
            val tomorrow = policy(next)
            val current = forDate(date)
            val spent = netSpending(expenses[key].orEmpty())
            val deduction = if (policy(date).deduct && tomorrow.deduct && spent > current.limit)
                (spent - current.limit).coerceAtMost(tomorrow.base) else 0L
            val rollover = if (key in completed)
                (state.approvedRollovers[key] ?: 0L).coerceIn(0, current.transferable(spent)) else 0L
            if (deduction > 0 || rollover > 0)
                adjustments[next] = DailyCredit(tomorrow.base, deduction, rollover)
        }
    }

    private fun policy(date: LocalDate) = policies.floorEntry(date.toString())?.value ?: fallback
    fun forDate(date: LocalDate) = adjustments[date] ?: DailyCredit(policy(date).base, 0, 0)
}
