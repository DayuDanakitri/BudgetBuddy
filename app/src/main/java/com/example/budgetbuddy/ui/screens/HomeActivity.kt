package com.example.budgetbuddy.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.budgetbuddy.data.model.Transaction
import com.example.budgetbuddy.databinding.ActivityHomeBinding
import com.example.budgetbuddy.ui.adapter.TransactionAdapter
import com.example.budgetbuddy.ui.viewmodel.MainViewModel
import com.example.budgetbuddy.utils.CurrencyFormatter

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(
            onItemClick = { transaction ->
                // Buka AddEditTransaction dalam mode edit
                val intent = Intent(this, AddEditTransactionActivity::class.java)
                intent.putExtra(AddEditTransactionActivity.EXTRA_TRANSACTION_ID, transaction.id)
                startActivity(intent)
            },
            onDeleteClick = { transaction ->
                showDeleteDialog(transaction)
            }
        )
        binding.rvTransactions.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.transactions.observe(this) { list ->
            adapter.submitList(list)
            binding.tvEmpty.visibility =
                if (list.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        viewModel.totalIncome.observe(this) { income ->
            binding.tvTotalIncome.text = CurrencyFormatter.format(income ?: 0.0)
        }

        viewModel.totalExpense.observe(this) { expense ->
            binding.tvTotalExpense.text = CurrencyFormatter.format(expense ?: 0.0)
        }

        // Balance = income - expense
        viewModel.totalIncome.observe(this) { updateBalance() }
        viewModel.totalExpense.observe(this) { updateBalance() }
    }

    private fun updateBalance() {
        val income  = viewModel.totalIncome.value  ?: 0.0
        val expense = viewModel.totalExpense.value ?: 0.0
        binding.tvBalance.text = CurrencyFormatter.format(income - expense)
    }

    private fun setupClickListeners() {
        binding.fab.setOnClickListener {
            startActivity(Intent(this, AddEditTransactionActivity::class.java))
        }

        binding.btnCategory.setOnClickListener {
            startActivity(Intent(this, CategoryActivity::class.java))
        }
    }

    private fun showDeleteDialog(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage("Yakin ingin menghapus transaksi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.delete(transaction)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
