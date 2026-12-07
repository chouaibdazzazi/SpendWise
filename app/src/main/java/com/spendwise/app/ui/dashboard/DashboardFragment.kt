package com.spendwise.app.ui.dashboard

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.components.Legend
import com.spendwise.app.R
import com.spendwise.app.databinding.FragmentDashboardBinding
import com.spendwise.app.models.Transaction
import com.spendwise.app.models.TransactionType
import com.spendwise.app.ui.common.NavigationHost
import com.spendwise.app.utils.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding: FragmentDashboardBinding
        get() = checkNotNull(_binding)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val transactions = createDemoTransactions()
        val income = transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val expenses = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        val currencyLabel = getString(R.string.currency_mad)

        binding.monthLabel.text = formatCurrentMonth()
        binding.balanceAmount.text = CurrencyFormatter.format(income - expenses, currencyLabel)
        binding.incomeAmount.text = CurrencyFormatter.format(income, currencyLabel)
        binding.expenseAmount.text = CurrencyFormatter.format(expenses, currencyLabel)
        binding.profileButton.setOnClickListener {
            (activity as? NavigationHost)?.navigateTo(R.id.nav_profile)
        }
        binding.viewAll.setOnClickListener {
            (activity as? NavigationHost)?.navigateTo(R.id.nav_transactions)
        }

        setupExpenseChart(transactions, expenses, currencyLabel)
        setupTransactions(transactions, currencyLabel)
    }

    override fun onDestroyView() {
        binding.latestTransactions.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private fun setupTransactions(transactions: List<Transaction>, currencyLabel: String) {
        val adapter = TransactionAdapter(
            currencyLabel = currencyLabel,
            incomeSign = getString(R.string.income_sign),
            expenseSign = getString(R.string.expense_sign)
        )
        binding.latestTransactions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            isNestedScrollingEnabled = false
            this.adapter = adapter
        }
        adapter.submitList(transactions.take(5))
    }

    private fun setupExpenseChart(
        transactions: List<Transaction>,
        totalExpenses: Double,
        currencyLabel: String
    ) {
        val expenseEntries = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.category }
            .map { (category, items) ->
                PieEntry(items.sumOf { it.amount }.toFloat(), category)
            }

        val context = requireContext()
        val density = resources.displayMetrics.density
        val chart = binding.expenseChart
        val dataSet = PieDataSet(expenseEntries, null).apply {
            colors = listOf(
                R.color.chart_1,
                R.color.chart_2,
                R.color.chart_3,
                R.color.chart_4,
                R.color.chart_5,
                R.color.chart_6
            ).map { ContextCompat.getColor(context, it) }
            sliceSpace = 3f
            selectionShift = 5f
            setDrawValues(false)
        }
        chart.apply {
            description.isEnabled = false
            setUsePercentValues(false)
            setDrawEntryLabels(false)
            isDrawHoleEnabled = true
            holeRadius = 68f
            transparentCircleRadius = 72f
            setHoleColor(ContextCompat.getColor(context, R.color.surface))
            setCenterText(createChartCenterText(totalExpenses, currencyLabel))
            setCenterTextSize(
                resources.getDimension(R.dimen.chart_center_text_size) / density
            )
            setCenterTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setExtraOffsets(8f, 4f, 8f, 4f)
            legend.apply {
                isEnabled = true
                verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
                horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                orientation = Legend.LegendOrientation.HORIZONTAL
                isWordWrapEnabled = true
                textColor = ContextCompat.getColor(context, R.color.text_secondary)
                textSize = resources.getDimension(R.dimen.chart_legend_text_size) / density
                form = Legend.LegendForm.CIRCLE
                formSize = 8f
                xEntrySpace = resources.getDimension(
                    R.dimen.chart_legend_horizontal_spacing
                ) / density
            }
            data = PieData(dataSet).apply {
                setDrawValues(false)
            }
            invalidate()
            animateY(800, Easing.EaseInOutQuad)
        }
    }

    private fun createChartCenterText(totalExpenses: Double, currencyLabel: String): SpannableString {
        val title = getString(R.string.chart_center_title)
        val amount = CurrencyFormatter.format(totalExpenses, currencyLabel)
        val centerText = SpannableString("$title\n$amount")
        val context = requireContext()
        val titleEnd = title.length
        val amountStart = titleEnd + 1

        centerText.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.text_secondary)),
            0,
            titleEnd,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        centerText.setSpan(
            AbsoluteSizeSpan(13, true),
            0,
            titleEnd,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        centerText.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.text_primary)),
            amountStart,
            centerText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        centerText.setSpan(
            AbsoluteSizeSpan(16, true),
            amountStart,
            centerText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        centerText.setSpan(
            StyleSpan(Typeface.BOLD),
            amountStart,
            centerText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return centerText
    }

    private fun formatCurrentMonth(): String {
        val month = SimpleDateFormat(
            getString(R.string.month_year_pattern),
            Locale.FRANCE
        ).format(Calendar.getInstance().time)
        return month.replaceFirstChar { character ->
            if (character.isLowerCase()) character.titlecase(Locale.FRANCE) else character.toString()
        }
    }

    private fun createDemoTransactions(): List<Transaction> {
        fun transactionDate(daysAgo: Int): String {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
            return SimpleDateFormat(
                getString(R.string.transaction_date_pattern),
                Locale.FRANCE
            ).format(calendar.time)
        }

        // TEMPORAIRE — remplacé par Room en Phase 2
        return listOf(
            Transaction(
                getString(R.string.transaction_restaurant),
                getString(R.string.category_restaurant),
                transactionDate(0),
                250.0,
                TransactionType.EXPENSE,
                R.drawable.ic_restaurant
            ),
            Transaction(
                getString(R.string.transaction_freelance),
                getString(R.string.category_freelance),
                transactionDate(1),
                2300.0,
                TransactionType.INCOME,
                R.drawable.ic_work
            ),
            Transaction(
                getString(R.string.transaction_electricity),
                getString(R.string.category_bills),
                transactionDate(2),
                340.0,
                TransactionType.EXPENSE,
                R.drawable.ic_electricity
            ),
            Transaction(
                getString(R.string.transaction_cafe),
                getString(R.string.category_food),
                transactionDate(3),
                65.0,
                TransactionType.EXPENSE,
                R.drawable.ic_coffee
            ),
            Transaction(
                getString(R.string.transaction_transport),
                getString(R.string.category_transport),
                transactionDate(4),
                180.0,
                TransactionType.EXPENSE,
                R.drawable.ic_transport
            ),
            Transaction(
                getString(R.string.transaction_groceries),
                getString(R.string.category_groceries),
                transactionDate(5),
                820.0,
                TransactionType.EXPENSE,
                R.drawable.ic_cart
            ),
            Transaction(
                getString(R.string.transaction_rent),
                getString(R.string.category_housing),
                transactionDate(6),
                4500.0,
                TransactionType.EXPENSE,
                R.drawable.ic_home
            ),
            Transaction(
                getString(R.string.transaction_salary),
                getString(R.string.category_income),
                transactionDate(7),
                12500.0,
                TransactionType.INCOME,
                R.drawable.ic_salary
            )
        )
    }
}
