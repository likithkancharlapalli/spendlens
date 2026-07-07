package com.likithk.spendlens.data

import com.likithk.spendlens.model.Category
import com.likithk.spendlens.model.Cents
import com.likithk.spendlens.model.Expense
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Storage boundary for expenses. The ViewModel depends only on this
 * interface, so the in-memory implementation below can be swapped for Room
 * or a network-backed source without touching UI or domain code.
 */
interface ExpenseRepository {
    val expenses: Flow<List<Expense>>

    suspend fun add(merchant: String, amount: Cents, category: Category, date: LocalDate): Expense

    suspend fun delete(id: Long): Boolean
}

/**
 * In-memory implementation over a [MutableStateFlow]; every mutation emits a
 * fresh immutable list, which is exactly the shape Compose wants to observe.
 */
class InMemoryExpenseRepository : ExpenseRepository {
    private val nextId = AtomicLong(1)
    private val state = MutableStateFlow<List<Expense>>(emptyList())

    override val expenses: StateFlow<List<Expense>> = state

    override suspend fun add(
        merchant: String,
        amount: Cents,
        category: Category,
        date: LocalDate,
    ): Expense {
        val expense = Expense(nextId.getAndIncrement(), merchant, amount, category, date)
        state.update { it + expense }
        return expense
    }

    override suspend fun delete(id: Long): Boolean {
        var removed = false
        state.update { current ->
            val filtered = current.filterNot { it.id == id }
            removed = filtered.size != current.size
            filtered
        }
        return removed
    }
}
