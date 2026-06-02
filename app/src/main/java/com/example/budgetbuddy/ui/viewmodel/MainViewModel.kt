package com.example.budgetbuddy.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.budgetbuddy.data.database.AppDatabase
import com.example.budgetbuddy.data.model.Transaction
import com.example.budgetbuddy.data.repository.TransactionRepository
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = TransactionRepository(
        AppDatabase.getInstance(application).transactionDao()
    )

    val transactions  = repo.getAllTransactions().asLiveData()
    val totalIncome   = repo.getTotalIncome().asLiveData()
    val totalExpense  = repo.getTotalExpense().asLiveData()

    fun insert(transaction: Transaction) = viewModelScope.launch {
        repo.insert(transaction)
    }

    fun update(transaction: Transaction) = viewModelScope.launch {
        repo.update(transaction)
    }

    fun delete(transaction: Transaction) = viewModelScope.launch {
        repo.delete(transaction)
    }

    suspend fun getById(id: Int) = repo.getById(id)
}
