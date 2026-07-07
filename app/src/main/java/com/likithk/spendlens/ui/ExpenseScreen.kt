package com.likithk.spendlens.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.likithk.spendlens.model.Category
import com.likithk.spendlens.model.Expense
import java.time.LocalDate

/** Screen is a pure function of [UiState]; all events flow up to the ViewModel. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(viewModel: ExpensesViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("spendlens") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SummaryCard(state)
            state.inputError?.let { error ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = viewModel::dismissError) { Text("Dismiss") }
                }
            }
            AddExpenseForm(
                onAdd = { merchant, amount, category ->
                    viewModel.addExpense(merchant, amount, category, LocalDate.now())
                },
                onSetBudget = viewModel::setBudget,
            )
            ExpenseList(state.expenses, onDelete = viewModel::deleteExpense)
        }
    }
}

@Composable
private fun SummaryCard(state: UiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("This month", style = MaterialTheme.typography.labelMedium)
            Text(state.summary.total.format(), style = MaterialTheme.typography.headlineMedium)

            state.summary.utilization?.let { utilization ->
                LinearProgressIndicator(
                    progress = { utilization.toFloat().coerceAtMost(1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    if (state.summary.overBudget) "Over budget!" else "${(utilization * 100).toInt()}% of budget",
                    color = if (state.summary.overBudget) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.summary.byCategory.forEach { (category, amount) ->
                    AssistChip(onClick = {}, label = { Text("${category.label} ${amount.format()}") })
                }
            }
        }
    }
}

@Composable
private fun AddExpenseForm(
    onAdd: (merchant: String, amount: String, category: Category) -> Unit,
    onSetBudget: (String) -> Unit,
) {
    var merchant by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.OTHER) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = merchant,
                onValueChange = { merchant = it },
                label = { Text("Merchant") },
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount") },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Category.entries.forEach { c ->
                FilterChip(
                    selected = category == c,
                    onClick = { category = c },
                    label = { Text(c.label) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = {
                onAdd(merchant, amount, category)
                merchant = ""
                amount = ""
            }) { Text("Add expense") }
            OutlinedTextField(
                value = budget,
                onValueChange = {
                    budget = it
                    onSetBudget(it)
                },
                label = { Text("Monthly budget") },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ExpenseList(expenses: List<Expense>, onDelete: (Long) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(expenses, key = { it.id }) { expense ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(expense.merchant, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${expense.category.label} · ${expense.date}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(expense.amount.format(), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(0.dp))
                    TextButton(onClick = { onDelete(expense.id) }) { Text("Delete") }
                }
            }
        }
    }
}
