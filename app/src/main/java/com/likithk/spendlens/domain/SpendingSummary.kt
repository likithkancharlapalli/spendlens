package com.likithk.spendlens.domain

import com.likithk.spendlens.model.Category
import com.likithk.spendlens.model.Cents
import com.likithk.spendlens.model.Expense
import java.time.YearMonth

/** Aggregated view of one month's spending against a budget. */
data class SpendingSummary(
    val month: YearMonth,
    val total: Cents,
    val byCategory: Map<Category, Cents>,
    val budget: Cents?,
) {
    /** Budget utilization in [0, ...]; 1.0 means exactly at budget. */
    val utilization: Double?
        get() = budget?.takeIf { it.value > 0 }?.let { total.value.toDouble() / it.value }

    val overBudget: Boolean
        get() = budget != null && total.value > budget.value

    companion object {
        /** Summarizes expenses that fall inside [month]; others are ignored. */
        fun forMonth(expenses: List<Expense>, month: YearMonth, budget: Cents?): SpendingSummary {
            val inMonth = expenses.filter { YearMonth.from(it.date) == month }
            val byCategory = inMonth
                .groupBy { it.category }
                .mapValues { (_, items) ->
                    items.fold(Cents.ZERO) { acc, e -> acc + e.amount }
                }
            val total = byCategory.values.fold(Cents.ZERO) { acc, c -> acc + c }
            return SpendingSummary(month, total, byCategory, budget)
        }
    }
}
