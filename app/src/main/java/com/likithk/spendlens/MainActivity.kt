package com.likithk.spendlens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.likithk.spendlens.data.InMemoryExpenseRepository
import com.likithk.spendlens.ui.ExpenseScreen
import com.likithk.spendlens.ui.ExpensesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val vm: ExpensesViewModel = viewModel(factory = Factory)
                ExpenseScreen(vm)
            }
        }
    }

    companion object {
        // Hand-rolled factory keeps the sample dependency-injection-free;
        // in a production app this would come from Hilt.
        private val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ExpensesViewModel(InMemoryExpenseRepository()) as T
        }
    }
}
