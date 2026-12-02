package com.spendingbuddy.app

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class DailyCreditsTest {
    private val day = LocalDate.parse("2026-11-30")
    private val key = day.toString()
    private val next = day.plusDays(1)
    private val base = BuddyState(dailyLimitPaise = 30000)
    private val complete = CheckIn(key, 1, noSpend = true)
    private val approved = base.copy(checkIns = listOf(complete), approvedRollovers = mapOf(key to 30000L))

    @Test fun rolloverExpiresEvenWhenBothDaysAreFinished() {
        val state = approved.copy(checkIns = listOf(complete, CheckIn(next.toString(), 2)),
            approvedRollovers = approved.approvedRollovers + (next.toString() to 30000L))
        val credits = DailyCredits(state)
        assertEquals(60000L, credits.forDate(next).limit)
        assertEquals(30000L, credits.forDate(next).transferable(0))
        assertEquals(60000L, credits.forDate(next.plusDays(1)).limit)
        assertEquals(30000L, credits.forDate(next.plusDays(2)).limit)
    }

    @Test fun partialSpendUsesOldestCreditFirstAndRefundsCannotMintRollover() {
        val state = approved.copy(expenses = listOf(Expense(date = key, amountPaise = 3555)))
        val today = DailyCredits(state).forDate(next)
        assertEquals(26445L, today.rollover)
        assertEquals(30000L, today.transferable(26445))
        assertEquals(25000L, today.transferable(31445))
        assertEquals(30000L, today.transferable(-5000))
        assertEquals(0L, today.transferable(60000))
    }

    @Test fun reopeningWithdrawsRolloverAndUndoRestoresIt() {
        val reopened = approved.copy(checkIns = emptyList(), expenses = listOf(
            Expense(id = "auto", date = key, amountPaise = 1000, source = SOURCE_AUTO, heldUntil = 12)),
            heldCheckIns = mapOf("auto" to complete))
        assertEquals(0L, DailyCredits(reopened).forDate(next).rollover)
        assertEquals(30000L, DailyCredits(undoAutoExpense(reopened, "auto", 10)).forDate(next).rollover)
        assertEquals(0L, DailyCredits(base.copy(checkIns = listOf(complete))).forDate(next).rollover)
    }

    @Test fun deductionIsOptionalAndFlooredAtZero() {
        val spent = base.copy(expenses = listOf(Expense(date = key, amountPaise = 35001)))
        assertEquals(30000L, DailyCredits(spent).forDate(next).limit)
        val enabled = spent.copy(deductOverspending = true, dailyPolicies = mapOf(key to DailyPolicy(30000, true)))
        assertEquals(24999L, DailyCredits(enabled).forDate(next).limit)
        val exhausted = enabled.copy(expenses = enabled.expenses + Expense(date = next.toString(), amountPaise = 90000))
        assertEquals(0L, DailyCredits(exhausted).forDate(next.plusDays(1)).limit)
        assertEquals(30000L, DailyCredits(exhausted).forDate(next.plusDays(2)).limit)
    }

    @Test fun mondayNoSpendAndTuesdayPurchasesDetermineWednesday() {
        val monday = approved.copy(deductOverspending = true, rolloverEnabled = true,
            dailyPolicies = mapOf(key to DailyPolicy(30000, true)))
        fun finishTuesday(amount: Long, accept: Boolean): DailyCredit {
            val state = monday.copy(expenses = listOf(Expense(date = next.toString(), amountPaise = amount)))
            val available = DailyCredits(state).forDate(next).transferable(amount)
            val finished = state.copy(checkIns = state.checkIns + CheckIn(next.toString(), 2),
                approvedRollovers = state.approvedRollovers + (next.toString() to if (accept) available else 0L))
            return DailyCredits(finished).forDate(next.plusDays(1))
        }
        assertEquals(45000L, finishTuesday(45000, true).limit)
        assertEquals(30000L, finishTuesday(45000, false).limit)
        assertEquals(25000L, finishTuesday(65000, true).limit)
    }

    @Test fun datedLimitAndBackupPreserveTheApprovedAmount() {
        val state = approved.copy(dailyPolicies = mapOf(key to DailyPolicy(30000, false),
            next.toString() to DailyPolicy(10000, true)), dailyLimitPaise = 10000)
        val restored = StateCodec.decode(StateCodec.encodeBackup(state))
        assertEquals(40000L, DailyCredits(restored).forDate(next).limit)
        assertEquals(approved.weeklyLimitPaise, restored.weeklyLimitPaise)
    }
}
