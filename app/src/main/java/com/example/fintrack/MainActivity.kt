package com.example.fintrack

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fintrack.data.database.AppDatabase
import com.example.fintrack.data.database.TransactionEntity
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private val databaseExecutor = Executors.newSingleThreadExecutor()

    private lateinit var tvTotalBalance: TextView
    private lateinit var tvIncome: TextView
    private lateinit var tvExpenses: TextView
    private lateinit var transactionContainer: LinearLayout

    private val amountFormat = DecimalFormat("#,##0.##")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val mainView = findViewById<View>(R.id.main)

        val initialLeft = mainView.paddingLeft
        val initialTop = mainView.paddingTop
        val initialRight = mainView.paddingRight
        val initialBottom = mainView.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(mainView) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                initialLeft + systemBars.left,
                initialTop + systemBars.top,
                initialRight + systemBars.right,
                initialBottom + systemBars.bottom
            )

            insets
        }

        tvTotalBalance = findViewById(R.id.tvTotalBalance)
        tvIncome = findViewById(R.id.tvIncome)
        tvExpenses = findViewById(R.id.tvExpenses)
        transactionContainer = findViewById(R.id.transactionContainer)

        @Suppress("DEPRECATION")
        findViewById<View>(R.id.tvHeaderProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        findViewById<View>(R.id.btnAddTransaction).setOnClickListener {
            startActivity(
                Intent(this, AddTransactionActivity::class.java)
            )
        }

        setupNavigation()

        findViewById<View>(R.id.btnAnalytics).setOnClickListener {
            startActivity(
                Intent(this, AnalyticsActivity::class.java)
            )
        }
    }

    private fun setupNavigation() {

        findViewById<View>(R.id.tvSeeAll).setOnClickListener {
            openTransactions()
        }

        BottomNavigationHelper.setup(this, "home")
    }

    private fun openTransactions() {
        startActivity(
            Intent(this, TransactionsActivity::class.java)
        )
    }

    override fun onResume() {
        super.onResume()
        loadDashboardData()
    }

    private fun loadDashboardData() {

        databaseExecutor.execute {
            try {
                val dao = AppDatabase.getDatabase(
                    applicationContext
                ).transactionDao()

                val income = dao.getTotalIncome()
                val expenses = dao.getTotalExpenses()
                val transactions = dao.getAllTransactions()

                val balance = income - expenses

                runOnUiThread {
                    tvTotalBalance.text =
                        "Rs. ${amountFormat.format(balance)}"

                    tvIncome.text =
                        "+ Rs. ${amountFormat.format(income)}"

                    tvExpenses.text =
                        "- Rs. ${amountFormat.format(expenses)}"

                    showTransactions(transactions)
                }

            } catch (e: Exception) {
                runOnUiThread {
                    tvTotalBalance.text = "Rs. 0"
                    tvIncome.text = "+ Rs. 0"
                    tvExpenses.text = "- Rs. 0"
                }
            }
        }
    }

    private fun showTransactions(
        transactions: List<TransactionEntity>
    ) {
        transactionContainer.removeAllViews()

        if (transactions.isEmpty()) {
            val emptyMessage = TextView(this).apply {
                text = "No transactions yet"
                textSize = 14f
                setTextColor(getColor(R.color.text_secondary))
                gravity = Gravity.CENTER
                setPadding(
                    dp(12),
                    dp(28),
                    dp(12),
                    dp(28)
                )
            }

            transactionContainer.addView(emptyMessage)
            return
        }

        transactions.forEach { transaction ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(16), 0, dp(16))
            }

            val icon = TextView(this).apply {
                text = transaction.category.firstOrNull()
                    ?.uppercase() ?: "T"
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.primary))
                setBackgroundColor(
                    getColor(R.color.primary_light)
                )
            }

            row.addView(
                icon,
                LinearLayout.LayoutParams(
                    dp(44),
                    dp(44)
                )
            )

            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }

            val categoryText = TextView(this).apply {
                text = transaction.category
                textSize = 15f
                setTextColor(getColor(R.color.text_primary))
                setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
                )
            }

            val dateText = TextView(this).apply {
                text = SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
                ).format(Date(transaction.date))

                textSize = 12f
                setTextColor(getColor(R.color.text_secondary))
            }

            details.addView(categoryText)
            details.addView(dateText)

            val detailsParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )

            detailsParams.marginStart = dp(12)
            row.addView(details, detailsParams)

            val isIncome = transaction.type == "Income"

            val amountText = TextView(this).apply {
                val sign = if (isIncome) "+" else "-"

                text = "$sign Rs. ${
                    amountFormat.format(transaction.amount)
                }"

                textSize = 14f

                setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
                )

                setTextColor(
                    getColor(
                        if (isIncome) {
                            R.color.income_green
                        } else {
                            R.color.expense_red
                        }
                    )
                )
            }

            row.addView(amountText)
            transactionContainer.addView(row)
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
