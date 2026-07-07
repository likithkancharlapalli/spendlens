package com.likithk.spendlens.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.likithk.spendlens.data.ExpenseRepository
import com.likithk.spendlens.domain.SpendingSummary
import com.likithk.spendlens.model.Category
import com.likithk.spendlens.model.Cents
import com.likithk.spendlens.model.Expense
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Everything the screen needs, in one immutable snapshot. */
data class UiState(
    val expenses: List<Expense> = emptyList(),
    val summary: SpendingSummary = SpendingSummary.forMonth(emptyList(), YearMonth.now(), null),
    val inputError: String? = null,
)

/**
 * MVVM: the ViewModel owns all state as [StateFlow]s and exposes intent
 * methods; the Composable is a pure function of [UiState]. Repository writes
 * run in [viewModelScope] coroutines.
 */
class ExpensesViewModel(
    private val repository: ExpenseRepository,
    private val currentMonth: () -> YearMonth = { YearMonth.now() },
) : ViewModel() {

    private val budget = MutableStateFlow<Cents?>(null)
    private val inputError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState> =
        combine(repository.expenses, budget, inputError) { expenses, budget, error ->
            UiState(
                expenses = expenses.sortedByDescending { it.date },
                summary = SpendingSummary.forMonth(expenses, currentMonth(), budget),
                inputError = error,
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState())

    /**
     * Validates and adds an expense. Rejections surface through
     * [UiState.inputError] instead of throwing at the UI.
     */
    fun addExpense(merchant: String, amountInput: String, category: Category, date: LocalDate) {
        val trimmed = merchant.trim()
        if (trimmed.isEmpty()) {
            inputError.value = "Merchant is required"
            return
        }
        val amount = Cents.parse(amountInput)
        if (amount == null || amount.value == 0L) {
            inputError.value = "Enter a valid, non-zero amount like 12.50"
            return
        }
        inputError.value = null
        viewModelScope.launch { repository.add(trimmed, amount, category, date) }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }

    /** Sets the monthly budget; blank clears it. */
    fun setBudget(input: String) {
        if (input.isBlank()) {
            budget.value = null
            inputError.value = null
            return
        }
        val parsed = Cents.parse(input)
        if (parsed == null) {
            inputError.value = "Enter a valid budget like 2000"
            return
        }
        inputError.value = null
        budget.update { parsed }
    }

    fun dismissError() {
        inputError.value = null
    }
}
