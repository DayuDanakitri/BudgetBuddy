package com.example.budgetbuddy.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.budgetbuddy.data.model.Transaction
import com.example.budgetbuddy.databinding.ItemTransactionBinding
import com.example.budgetbuddy.utils.CurrencyFormatter
import com.example.budgetbuddy.utils.DateUtils

class TransactionAdapter(
    private val onItemClick: (Transaction) -> Unit,
    private val onDeleteClick: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            binding.tvAmount.text = CurrencyFormatter.format(transaction.amount)
            binding.tvNote.text   = transaction.note.ifEmpty { "Tidak ada catatan" }
            binding.tvDate.text   = DateUtils.formatDate(transaction.date)
            binding.tvType.text   = transaction.type

            // Warna amount: hijau untuk income, merah untuk expense
            val colorRes = if (transaction.type == "INCOME")
                android.R.color.holo_green_dark
            else
                android.R.color.holo_red_dark
            binding.tvAmount.setTextColor(
                binding.root.context.getColor(colorRes)
            )

            binding.root.setOnClickListener { onItemClick(transaction) }
            binding.btnDelete.setOnClickListener { onDeleteClick(transaction) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction) =
            oldItem == newItem
    }
}
