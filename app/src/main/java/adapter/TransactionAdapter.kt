package com.cgatical.alkewallet.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cgatical.alkewallet.data.model.Transaction
import com.cgatical.alkewallet.databinding.ItemTransactionBinding
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    private val transactions = mutableListOf<Transaction>()

    fun submitList(newTransactions: List<Transaction>) {
        transactions.clear()
        transactions.addAll(newTransactions)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(transactions[position])
    }

    override fun getItemCount() = transactions.size

    class TransactionViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            binding.tvDescription.text = transaction.description

            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            binding.tvDate.text = dateFormat.format(Date(transaction.timestamp))

            val amount = if (transaction.type == "DEPOSIT") {
                "+$${String.format("%.2f", transaction.amount)}"
            } else {
                "-$${String.format("%.2f", transaction.amount)}"
            }

            binding.tvAmount.text = amount
            binding.tvAmount.setTextColor(
                if (transaction.type == "DEPOSIT") {
                    Color.parseColor("#4CAF50")
                } else {
                    Color.parseColor("#F44336")
                }
            )
        }
    }
}
