package com.spendwise.app.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.spendwise.app.R
import com.spendwise.app.databinding.ItemTransactionBinding
import com.spendwise.app.models.Transaction
import com.spendwise.app.models.TransactionType
import com.spendwise.app.utils.CurrencyFormatter
import kotlin.math.abs

class TransactionAdapter(
    private val currencyLabel: String,
    private val incomeSign: String,
    private val expenseSign: String
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    private val transactions = mutableListOf<Transaction>()

    fun submitList(items: List<Transaction>) {
        transactions.clear()
        transactions.addAll(items)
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

    override fun getItemCount(): Int = transactions.size

    inner class TransactionViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            val context = binding.root.context
            val isIncome = transaction.type == TransactionType.INCOME
            val amountColor = if (isIncome) R.color.success else R.color.danger
            val sign = if (isIncome) incomeSign else expenseSign

            binding.transactionIcon.setImageResource(transaction.iconRes)
            ImageViewCompat.setImageTintList(
                binding.transactionIcon,
                ContextCompat.getColorStateList(context, R.color.gold)
            )
            binding.transactionTitle.text = transaction.title
            binding.transactionMetadata.text = context.getString(
                R.string.transaction_metadata,
                transaction.category,
                transaction.date
            )
            binding.transactionAmount.text =
                sign + CurrencyFormatter.format(abs(transaction.amount), currencyLabel)
            binding.transactionAmount.setTextColor(ContextCompat.getColor(context, amountColor))
        }
    }
}
