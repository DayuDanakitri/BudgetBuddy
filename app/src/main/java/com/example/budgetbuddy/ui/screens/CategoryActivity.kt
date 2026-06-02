package com.example.budgetbuddy.ui.screens

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.RadioGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.budgetbuddy.R
import com.example.budgetbuddy.data.model.Category
import com.example.budgetbuddy.databinding.ActivityCategoryBinding
import com.example.budgetbuddy.ui.adapter.CategoryAdapter
import com.example.budgetbuddy.ui.viewmodel.CategoryViewModel

class CategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryBinding
    private val viewModel: CategoryViewModel by viewModels()
    private lateinit var adapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        adapter = CategoryAdapter(
            onEditClick   = { category -> showCategoryDialog(category) },
            onDeleteClick = { category -> showDeleteDialog(category) }
        )
        binding.rvCategories.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.allCategories.observe(this) { categories ->
            adapter.submitList(categories)
        }
    }

    private fun setupClickListeners() {
        binding.fab.setOnClickListener {
            showCategoryDialog(null)
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun showCategoryDialog(category: Category?) {
        val isEdit = category != null
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_category, null)

        val etName    = dialogView.findViewById<EditText>(R.id.etCategoryName)
        val etEmoji   = dialogView.findViewById<EditText>(R.id.etCategoryEmoji)
        val rgType    = dialogView.findViewById<RadioGroup>(R.id.rgType)

        // Isi form jika mode edit
        if (isEdit) {
            etName.setText(category!!.name)
            etEmoji.setText(category.iconEmoji)
            if (category.type == "INCOME")
                rgType.check(R.id.rbIncome)
            else
                rgType.check(R.id.rbExpense)
        }

        AlertDialog.Builder(this)
            .setTitle(if (isEdit) "Edit Kategori" else "Tambah Kategori")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val name  = etName.text.toString().trim()
                val emoji = etEmoji.text.toString().trim()
                val type  = if (rgType.checkedRadioButtonId == R.id.rbIncome)
                    "INCOME" else "EXPENSE"

                if (name.isEmpty()) return@setPositiveButton

                if (isEdit) {
                    viewModel.update(category!!.copy(name = name, iconEmoji = emoji, type = type))
                } else {
                    viewModel.insert(Category(name = name, iconEmoji = emoji, type = type))
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteDialog(category: Category) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kategori")
            .setMessage("Menghapus kategori '${category.name}' juga akan menghapus semua transaksinya. Lanjutkan?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.delete(category)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
