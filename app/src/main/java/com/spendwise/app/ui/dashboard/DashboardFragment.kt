package com.spendwise.app.ui.dashboard

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.spendwise.app.R
import com.spendwise.app.SpendWiseApp
import com.spendwise.app.databinding.FragmentDashboardBinding
import com.spendwise.app.models.Transaction
import com.spendwise.app.ui.common.NavigationHost
import com.spendwise.app.utils.CurrencyFormatter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding: FragmentDashboardBinding
        get() = checkNotNull(_binding)
    private val viewModel: DashboardViewModel by viewModels {
        (requireActivity().application as SpendWiseApp).dashboardViewModelFactory
    }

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

        binding.profileButton.setOnClickListener {
            (activity as? NavigationHost)?.navigateTo(R.id.nav_profile)
        }
        binding.viewAll.setOnClickListener {
            (activity as? NavigationHost)?.navigateTo(R.id.nav_transactions)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    override fun onDestroyView() {
        binding.latestTransactions.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private fun render(state: DashboardUiState) {
        val currencyLabel = getString(R.string.currency_mad)
        binding.monthLabel.text = formatCurrentMonth()
        binding.balanceAmount.text = CurrencyFormatter.format(state.balance, currencyLabel)
        binding.incomeAmount.text = CurrencyFormatter.format(state.income, currencyLabel)
        binding.expenseAmount.text = CurrencyFormatter.format(state.expenses, currencyLabel)
        binding.emptyStateMessage.isVisible = state.isEmpty
        setupExpenseChart(state.expensesByCategory, state.expenses, currencyLabel)
        setupTransactions(state.latestTransactions, currencyLabel)
    }

    private fun setupExpenseChart(
        expensesByCategory: List<com.spendwise.app.data.local.dao.CategoryExpenseTotal>,
        totalExpenses: Double,
        currencyLabel: String
    ) {
        val context = requireContext()
        val density = resources.displayMetrics.density
        val chart = binding.expenseChart
        val chartColors = listOf(
                R.color.chart_1,
                R.color.chart_2,
                R.color.chart_3,
                R.color.chart_4,
                R.color.chart_5,
                R.color.chart_6
            ).map { ContextCompat.getColor(context, it) }
        val expenseEntries = expensesByCategory.map { item ->
            PieEntry(item.totalAmount.toFloat(), item.category)
        }
        val dataSet = PieDataSet(expenseEntries, null).apply {
            colors = expenseEntries.indices.map { chartColors[it % chartColors.size] }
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
            setTransparentCircleColor(ContextCompat.getColor(context, R.color.surface))
            setTransparentCircleAlpha(110)
            if (expenseEntries.isEmpty()) {
                setCenterText(getString(R.string.empty_chart_message))
                setCenterTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            } else {
                setCenterText(createChartCenterText(totalExpenses, currencyLabel))
                setCenterTextColor(ContextCompat.getColor(context, R.color.text_primary))
            }
            setCenterTextSize(16f)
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
        adapter.submitList(transactions)
    }

    private fun createChartCenterText(totalExpenses: Double, currencyLabel: String): SpannableString {
        val title = getString(R.string.chart_center_title)
        val amount = CurrencyFormatter.format(totalExpenses, currencyLabel)
        val centerText = SpannableString("$title\n$amount")
        val context = requireContext()
        val amountStart = title.length + 1

        centerText.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.text_secondary)),
            0,
            title.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        centerText.setSpan(
            RelativeSizeSpan(0.8f),
            0,
            title.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        centerText.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.text_primary)),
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

}
