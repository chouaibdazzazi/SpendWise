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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

            binding.transactionIcon.setImageResource(categoryIcon(transaction.category))
            ImageViewCompat.setImageTintList(
                binding.transactionIcon,
                ContextCompat.getColorStateList(context, R.color.gold)
            )
            binding.transactionTitle.text = transaction.description
            binding.transactionMetadata.text = context.getString(
                R.string.transaction_metadata,
                transaction.category,
                SimpleDateFormat(
                    context.getString(R.string.transaction_date_pattern),
                    Locale.FRANCE
                ).format(Date(transaction.date))
            )
            binding.transactionAmount.text =
                sign + CurrencyFormatter.format(abs(transaction.amount), currencyLabel)
            binding.transactionAmount.setTextColor(ContextCompat.getColor(context, amountColor))
        }

        private fun categoryIcon(category: String): Int {
            val context = binding.root.context
            return when (category) {
                context.getString(R.string.category_restaurant) -> R.drawable.ic_restaurant
                context.getString(R.string.category_groceries) -> R.drawable.ic_cart
                context.getString(R.string.category_transport) -> R.drawable.ic_transport
                context.getString(R.string.category_food) -> R.drawable.ic_coffee
                context.getString(R.string.category_housing) -> R.drawable.ic_home
                context.getString(R.string.category_bills) -> R.drawable.ic_electricity
                context.getString(R.string.category_salary) -> R.drawable.ic_salary
                context.getString(R.string.category_freelance) -> R.drawable.ic_work
                context.getString(R.string.category_health) -> R.drawable.ic_savings
                else -> R.drawable.ic_transactions
            }
        }
    }
}
