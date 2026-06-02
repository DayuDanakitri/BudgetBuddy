package com.example.budgetbuddy.data.repository

import com.example.budgetbuddy.data.database.TransactionDao
import com.example.budgetbuddy.data.model.Transaction

class TransactionRepository(private val dao: TransactionDao) {

    fun getAllTransactions() = dao.getAllTransactions()

    fun getTotalIncome() = dao.getTotalIncome()

    fun getTotalExpense() = dao.getTotalExpense()

    suspend fun getById(id: Int) = dao.getById(id)

    suspend fun insert(transaction: Transaction) = dao.insert(transaction)

    suspend fun update(transaction: Transaction) = dao.update(transaction)

    suspend fun delete(transaction: Transaction) = dao.delete(transaction)
}
