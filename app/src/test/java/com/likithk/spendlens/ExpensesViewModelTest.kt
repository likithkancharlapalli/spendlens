package com.likithk.spendlens

import com.likithk.spendlens.data.InMemoryExpenseRepository
import com.likithk.spendlens.model.Category
import com.likithk.spendlens.model.Cents
import com.likithk.spendlens.ui.ExpensesViewModel
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpensesViewModelTest {

    private val month = YearMonth.of(2026, 7)
    private val today = LocalDate.of(2026, 7, 15)

    @Before
    fun setUp() {
        // viewModelScope launches on Dispatchers.Main; redirect it to the test dispatcher.
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = ExpensesViewModel(InMemoryExpenseRepository()) { month }

    @Test
    fun `valid expense lands in state and summary`() = runTest {
        val vm = viewModel()
        vm.addExpense("Coffee Shop", "4.50", Category.FOOD, today)

        val state = vm.uiState.value
        assertEquals(1, state.expenses.size)
        assertEquals(Cents(450), state.expenses[0].amount)
        assertEquals(Cents(450), state.summary.total)
        assertNull(state.inputError)
    }

    @Test
    fun `blank merchant is rejected with an error and nothing is added`() = runTest {
        val vm = viewModel()
        vm.addExpense("   ", "4.50", Category.FOOD, today)

        val state = vm.uiState.value
        assertTrue(state.expenses.isEmpty())
        assertNotNull(state.inputError)
    }

    @Test
    fun `invalid amount is rejected with an error`() = runTest {
        val vm = viewModel()
        vm.addExpense("Coffee", "4.505", Category.FOOD, today)

        assertTrue(vm.uiState.value.expenses.isEmpty())
        assertNotNull(vm.uiState.value.inputError)
    }

    @Test
    fun `delete removes the expense`() = runTest {
        val vm = viewModel()
        vm.addExpense("Coffee", "4.50", Category.FOOD, today)
        val id = vm.uiState.value.expenses[0].id

        vm.deleteExpense(id)

        assertTrue(vm.uiState.value.expenses.isEmpty())
        assertEquals(Cents.ZERO, vm.uiState.value.summary.total)
    }

    @Test
    fun `budget drives over-budget flag`() = runTest {
        val vm = viewModel()
        vm.addExpense("Flights", "1200", Category.TRAVEL, today)
        vm.setBudget("1000")

        assertTrue(vm.uiState.value.summary.overBudget)

        vm.setBudget("2000")
        assertEquals(0.6, vm.uiState.value.summary.utilization!!, 1e-9)
    }

    @Test
    fun `blank budget clears it`() = runTest {
        val vm = viewModel()
        vm.setBudget("1000")
        vm.setBudget("")
        assertNull(vm.uiState.value.summary.budget)
    }

    @Test
    fun `expenses sort newest first`() = runTest {
        val vm = viewModel()
        vm.addExpense("Old", "1", Category.OTHER, today.minusDays(5))
        vm.addExpense("New", "1", Category.OTHER, today)

        assertEquals(listOf("New", "Old"), vm.uiState.value.expenses.map { it.merchant })
    }
}
