package com.example.fintrack

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.fintrack.data.database.AppDatabase
import com.example.fintrack.data.database.TransactionEntity
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class AnalyticsActivity : AppCompatActivity() {

    private val databaseExecutor = Executors.newSingleThreadExecutor()
    private val amountFormat = DecimalFormat("#,##0.##")

    private lateinit var tvReportMonth: TextView
    private lateinit var tvAnalyticsBalance: TextView
    private lateinit var tvAnalyticsIncome: TextView
    private lateinit var tvAnalyticsExpenses: TextView
    private lateinit var comparisonContainer: LinearLayout
    private lateinit var categoryContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analytics)

        tvReportMonth = findViewById(R.id.tvReportMonth)
        tvAnalyticsBalance = findViewById(R.id.tvAnalyticsBalance)
        tvAnalyticsIncome = findViewById(R.id.tvAnalyticsIncome)
        tvAnalyticsExpenses = findViewById(R.id.tvAnalyticsExpenses)
        comparisonContainer = findViewById(R.id.comparisonContainer)
        categoryContainer = findViewById(R.id.categoryContainer)

        @Suppress("DEPRECATION")
        findViewById<View>(R.id.btnAnalyticsBack).setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        loadAnalytics()
    }

    private fun loadAnalytics() {
        databaseExecutor.execute {
            try {
                val transactions = AppDatabase
                    .getDatabase(applicationContext)
                    .transactionDao()
                    .getAllTransactions()

                val calendar = Calendar.getInstance()

                val currentMonth = calendar.get(Calendar.MONTH)
                val currentYear = calendar.get(Calendar.YEAR)

                val monthTransactions = transactions.filter { transaction ->
                    calendar.timeInMillis = transaction.date

                    calendar.get(Calendar.MONTH) == currentMonth &&
                            calendar.get(Calendar.YEAR) == currentYear
                }

                val income = monthTransactions
                    .filter { it.type == "Income" }
                    .sumOf { it.amount }

                val expenses = monthTransactions
                    .filter { it.type == "Expense" }
                    .sumOf { it.amount }

                val balance = income - expenses

                val categoryExpenses = monthTransactions
                    .filter { it.type == "Expense" }
                    .groupBy { it.category }
                    .mapValues { entry ->
                        entry.value.sumOf { it.amount }
                    }
                    .toList()
                    .sortedByDescending { it.second }

                val monthName = SimpleDateFormat(
                    "MMMM yyyy",
                    Locale.getDefault()
                ).format(Date())

                runOnUiThread {
                    tvReportMonth.text = "Monthly Overview • $monthName"

                    tvAnalyticsBalance.text =
                        "Rs. ${amountFormat.format(balance)}"

                    tvAnalyticsIncome.text =
                        "Rs. ${amountFormat.format(income)}"

                    tvAnalyticsExpenses.text =
                        "Rs. ${amountFormat.format(expenses)}"

                    showComparison(income, expenses)
                    showCategoryExpenses(categoryExpenses)
                }

            } catch (e: Exception) {
                runOnUiThread {
                    tvReportMonth.text = "Unable to load report"
                }
            }
        }
    }

    private fun showComparison(
        income: Double,
        expenses: Double
    ) {
        comparisonContainer.removeAllViews()

        val maximum = maxOf(income, expenses, 1.0)

        addComparisonRow(
            "Income",
            income,
            maximum,
            R.color.income_green
        )

        addComparisonRow(
            "Expenses",
            expenses,
            maximum,
            R.color.expense_red
        )
    }

    private fun addComparisonRow(
        label: String,
        amount: Double,
        maximum: Double,
        color: Int
    ) {
        val title = TextView(this).apply {
            text = "$label: Rs. ${amountFormat.format(amount)}"
            textSize = 14f
            setTextColor(getColor(R.color.text_primary))
        }

        comparisonContainer.addView(title)

        val progress = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progress = ((amount / maximum) * 100).toInt()
            progressTintList =
                android.content.res.ColorStateList.valueOf(
                    getColor(color)
                )
            progressBackgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    getColor(R.color.primary_light)
                )
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(12)
        )

        params.topMargin = dp(8)
        params.bottomMargin = dp(18)

        comparisonContainer.addView(progress, params)
    }

    private fun showCategoryExpenses(
        categories: List<Pair<String, Double>>
    ) {
        categoryContainer.removeAllViews()

        if (categories.isEmpty()) {
            val emptyMessage = TextView(this).apply {
                text = "No expenses recorded this month"
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.text_secondary))
                setPadding(dp(8), dp(20), dp(8), dp(20))
            }

            categoryContainer.addView(emptyMessage)
            return
        }

        val maximum = categories.maxOf { it.second }.coerceAtLeast(1.0)

        categories.forEach { (category, amount) ->

            val title = TextView(this).apply {
                text = "$category  •  Rs. ${amountFormat.format(amount)}"
                textSize = 14f
                setTextColor(getColor(R.color.text_primary))
            }

            categoryContainer.addView(title)

            val progress = ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
            ).apply {
                max = 100
                this.progress = ((amount / maximum) * 100).toInt()
                progressTintList =
                    android.content.res.ColorStateList.valueOf(
                        getColor(R.color.primary)
                    )
                progressBackgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        getColor(R.color.primary_light)
                    )
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(12)
            )

            params.topMargin = dp(8)
            params.bottomMargin = dp(18)

            categoryContainer.addView(progress, params)
        }
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    override fun onDestroy() {
        databaseExecutor.shutdown()
        super.onDestroy()
    }
}
