package com.example.budgetbuddy.ui.screens

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.budgetbuddy.data.model.Category
import com.example.budgetbuddy.data.model.Transaction
import com.example.budgetbuddy.databinding.ActivityAddEditTransactionBinding
import com.example.budgetbuddy.ui.viewmodel.CategoryViewModel
import com.example.budgetbuddy.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class AddEditTransactionActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
    }

    private lateinit var binding: ActivityAddEditTransactionBinding
    private val mainViewModel: MainViewModel by viewModels()
    private val categoryViewModel: CategoryViewModel by viewModels()

    private var editTransaction: Transaction? = null
    private var categoryList: List<Category> = emptyList()
    private var selectedType = "EXPENSE"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTypeToggle()
        setupObservers()
        setupClickListeners()
        checkEditMode()
    }

    private fun setupTypeToggle() {
        // Default: Expense dipilih
        updateTypeUI("EXPENSE")

        binding.btnIncome.setOnClickListener {
            selectedType = "INCOME"
            updateTypeUI("INCOME")
        }

        binding.btnExpense.setOnClickListener {
            selectedType = "EXPENSE"
            updateTypeUI("EXPENSE")
        }
    }

    private fun updateTypeUI(type: String) {
        selectedType = type
        val isIncome = type == "INCOME"

        binding.btnIncome.isSelected  = isIncome
        binding.btnExpense.isSelected = !isIncome

        // Filter spinner kategori sesuai type yang dipilih
        val filtered = categoryList.filter { it.type == type }
        updateSpinner(filtered)
    }

    private fun setupObservers() {
        categoryViewModel.allCategories.observe(this) { categories ->
            categoryList = categories
            val filtered = categories.filter { it.type == selectedType }
            updateSpinner(filtered)
        }
    }

    private fun updateSpinner(categories: List<Category>) {
        val labels = categories.map { "${it.iconEmoji} ${it.name}" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener { saveTransaction() }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun checkEditMode() {
        val transactionId = intent.getIntExtra(EXTRA_TRANSACTION_ID, -1)
        if (transactionId == -1) {
            binding.tvTitle.text = "Tambah Transaksi"
            return
        }

        // Mode edit: load data transaksi
        binding.tvTitle.text = "Edit Transaksi"
        lifecycleScope.launch {
            val transaction = mainViewModel.getById(transactionId)
            transaction?.let { populateForm(it) }
        }
    }

    private fun populateForm(transaction: Transaction) {
        editTransaction = transaction
        selectedType = transaction.type
        updateTypeUI(transaction.type)

        binding.etAmount.setText(transaction.amount.toInt().toString())
        binding.etNote.setText(transaction.note)

        // Set spinner ke kategori yang sesuai setelah list diload
        categoryViewModel.allCategories.observe(this) { categories ->
            val filtered = categories.filter { it.type == transaction.type }
            val index = filtered.indexOfFirst { it.id == transaction.categoryId }
            if (index >= 0) binding.spinnerCategory.setSelection(index)
        }
    }

    private fun saveTransaction() {
        val amountStr = binding.etAmount.text.toString().trim()
        if (amountStr.isEmpty()) {
            binding.etAmount.error = "Jumlah tidak boleh kosong"
            return
        }

        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            binding.etAmount.error = "Jumlah tidak valid"
            return
        }

        val filtered = categoryList.filter { it.type == selectedType }
        if (filtered.isEmpty()) {
            Toast.makeText(this, "Belum ada kategori untuk tipe ini", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedCategory = filtered[binding.spinnerCategory.selectedItemPosition]
        val note = binding.etNote.text.toString().trim()

        if (editTransaction != null) {
            // Mode edit
            val updated = editTransaction!!.copy(
                categoryId = selectedCategory.id,
                amount     = amount,
                note       = note,
                type       = selectedType
            )
            mainViewModel.update(updated)
            Toast.makeText(this, "Transaksi diperbarui", Toast.LENGTH_SHORT).show()
        } else {
            // Mode tambah
            val newTransaction = Transaction(
                categoryId = selectedCategory.id,
                amount     = amount,
                note       = note,
                type       = selectedType
            )
            mainViewModel.insert(newTransaction)
            Toast.makeText(this, "Transaksi ditambahkan", Toast.LENGTH_SHORT).show()
        }

        finish()
    }
}
