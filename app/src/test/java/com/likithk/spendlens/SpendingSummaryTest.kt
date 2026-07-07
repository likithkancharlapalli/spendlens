package com.likithk.spendlens

import com.likithk.spendlens.domain.SpendingSummary
import com.likithk.spendlens.model.Category
import com.likithk.spendlens.model.Cents
import com.likithk.spendlens.model.Expense
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpendingSummaryTest {

    private val july = YearMonth.of(2026, 7)

    private fun expense(id: Long, amount: Long, category: Category, day: Int, month: Int = 7) =
        Expense(id, "m$id", Cents(amount), category, LocalDate.of(2026, month, day))

    @Test
    fun `sums only the requested month`() {
        val expenses = listOf(
            expense(1, 1000, Category.FOOD, day = 3),
            expense(2, 2500, Category.TRAVEL, day = 15),
            expense(3, 99999, Category.OTHER, day = 1, month = 6), // June: excluded
        )
        val summary = SpendingSummary.forMonth(expenses, july, budget = null)
        assertEquals(Cents(3500), summary.total)
    }

    @Test
    fun `groups by category`() {
        val expenses = listOf(
            expense(1, 1000, Category.FOOD, day = 3),
            expense(2, 500, Category.FOOD, day = 4),
            expense(3, 2000, Category.SOFTWARE, day = 5),
        )
        val summary = SpendingSummary.forMonth(expenses, july, budget = null)
        assertEquals(Cents(1500), summary.byCategory[Category.FOOD])
        assertEquals(Cents(2000), summary.byCategory[Category.SOFTWARE])
        assertNull(summary.byCategory[Category.TRAVEL])
    }

    @Test
    fun `utilization and over-budget flags`() {
        val expenses = listOf(expense(1, 7500, Category.TRAVEL, day = 10))

        val under = SpendingSummary.forMonth(expenses, july, budget = Cents(10000))
        assertEquals(0.75, under.utilization!!, 1e-9)
        assertFalse(under.overBudget)

        val over = SpendingSummary.forMonth(expenses, july, budget = Cents(5000))
        assertTrue(over.overBudget)
    }

    @Test
    fun `no budget means no utilization`() {
        val summary = SpendingSummary.forMonth(emptyList(), july, budget = null)
        assertNull(summary.utilization)
        assertFalse(summary.overBudget)
    }
}
