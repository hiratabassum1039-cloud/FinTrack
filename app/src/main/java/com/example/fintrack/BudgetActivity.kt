package com.example.fintrack

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fintrack.data.database.AppDatabase
import com.example.fintrack.data.database.BudgetEntity
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class BudgetActivity : AppCompatActivity() {

    private val databaseExecutor = Executors.newSingleThreadExecutor()

    private lateinit var budgetListContainer: LinearLayout

    private val amountFormat = DecimalFormat("#,##0.##")

    private val monthKey: String
        get() = SimpleDateFormat(
            "yyyy-MM",
            Locale.getDefault()
        ).format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_budgets)

        budgetListContainer = findViewById(
            R.id.budgetListContainer
        )

        findViewById<Button>(R.id.btnSetBudget)
            .setOnClickListener {
                showBudgetDialog()
            }

        BottomNavigationHelper.setup(this, "budgets")
    }

    override fun onResume() {
        super.onResume()
        loadBudgets()
    }

    private fun loadBudgets() {

        databaseExecutor.execute {

            try {
                val dao = AppDatabase.getDatabase(
                    applicationContext
                )

                val budgets = dao.budgetDao()
                    .getBudgetsForMonth(monthKey)

                val transactions = dao.transactionDao()
                    .getAllTransactions()

                val currentMonthTransactions =
                    transactions.filter { transaction ->

                        val transactionMonth =
                            SimpleDateFormat(
                                "yyyy-MM",
                                Locale.getDefault()
                            ).format(Date(transaction.date))

                        transactionMonth == monthKey &&
                                transaction.type == "Expense"
                    }

                val spending = currentMonthTransactions
                    .groupBy { it.category }
                    .mapValues { entry ->
                        entry.value.sumOf { it.amount }
                    }

                runOnUiThread {
                    showBudgets(budgets, spending)
                }

            } catch (e: Exception) {

                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Unable to load budgets: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun showBudgets(
        budgets: List<BudgetEntity>,
        spending: Map<String, Double>
    ) {

        budgetListContainer.removeAllViews()

        if (budgets.isEmpty()) {

            val emptyText = TextView(this).apply {
                text = "No budgets set for this month.\nTap the button above to create one."
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.text_secondary))
                setPadding(
                    dp(12),
                    dp(35),
                    dp(12),
                    dp(35)
                )
            }

            budgetListContainer.addView(emptyText)
            return
        }

        budgets.forEach { budget ->

            val spent = spending[budget.category] ?: 0.0

            val remaining = budget.monthlyLimit - spent

            val progressPercent = (
                    (spent / budget.monthlyLimit) * 100
                    ).toInt().coerceAtLeast(0)

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(
                    dp(16),
                    dp(16),
                    dp(16),
                    dp(16)
                )
                setBackgroundResource(R.drawable.bg_card)
            }

            val categoryText = TextView(this).apply {
                text = budget.category
                textSize = 17f
                setTextColor(getColor(R.color.text_primary))
                setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
                )
            }

            val limitText = TextView(this).apply {
                text = "Budget: Rs. ${amountFormat.format(budget.monthlyLimit)}"
                textSize = 13f
                setTextColor(getColor(R.color.text_secondary))
                setPadding(0, dp(8), 0, 0)
            }

            val spentText = TextView(this).apply {
                text = "Spent: Rs. ${amountFormat.format(spent)}"
                textSize = 14f
                setTextColor(getColor(R.color.text_primary))
                setPadding(0, dp(8), 0, 0)
            }

            val progressBar = ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
            ).apply {

                max = 100

                progress = progressPercent.coerceAtMost(100)

                progressTintList =
                    android.content.res.ColorStateList.valueOf(
                        getColor(
                            if (spent > budget.monthlyLimit) {
                                R.color.expense_red
                            } else {
                                R.color.primary
                            }
                        )
                    )

                progressBackgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        getColor(R.color.primary_light)
                    )

                setPadding(0, dp(10), 0, dp(5))
            }

            val remainingText = TextView(this).apply {

                text = if (remaining >= 0) {
                    "Remaining: Rs. ${amountFormat.format(remaining)}"
                } else {
                    "Over budget by: Rs. ${amountFormat.format(-remaining)}"
                }

                textSize = 13f

                setTextColor(
                    getColor(
                        if (remaining < 0) {
                            R.color.expense_red
                        } else {
                            R.color.income_green
                        }
                    )
                )

                setPadding(0, dp(8), 0, 0)
            }

            val buttonRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
                setPadding(0, dp(12), 0, 0)
            }

            val editButton = createActionButton(
                "Edit",
                getColor(R.color.income_green)
            ).apply {
                setOnClickListener {
                    showBudgetDialog(budget)
                }
            }

            val deleteButton = createActionButton(
                "Delete",
                getColor(R.color.expense_red)
            ).apply {
                setOnClickListener {
                    confirmDelete(budget.id)
                }
            }

            val deleteParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(10)
            }

            buttonRow.addView(editButton)
            buttonRow.addView(deleteButton, deleteParams)

            card.addView(categoryText)
            card.addView(limitText)
            card.addView(spentText)
            card.addView(progressBar)
            card.addView(remainingText)
            card.addView(buttonRow)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = dp(14)

            budgetListContainer.addView(card, params)
        }
    }

    private fun createActionButton(
        label: String,
        color: Int
    ): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)

            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(12).toFloat()
                setColor(color)
            }

            setPadding(dp(18), 0, dp(18), 0)
            minHeight = dp(42)
            minimumHeight = dp(42)
        }
    }

    private fun showBudgetDialog(
        existingBudget: BudgetEntity? = null
    ) {

        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(20),
                dp(10),
                dp(20),
                dp(5)
            )
        }

        val categorySpinner = Spinner(this)

        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.transaction_categories,
            android.R.layout.simple_spinner_item
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        categorySpinner.adapter = adapter

        val amountInput = EditText(this).apply {
            hint = "Monthly budget amount"

            inputType =
                android.text.InputType.TYPE_CLASS_NUMBER or
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        dialogLayout.addView(categorySpinner)
        dialogLayout.addView(amountInput)

        if (existingBudget != null) {

            val position = (0 until categorySpinner.count)
                .firstOrNull {
                    categorySpinner
                        .getItemAtPosition(it)
                        .toString() == existingBudget.category
                }

            if (position != null) {
                categorySpinner.setSelection(position)
            }

            amountInput.setText(
                existingBudget.monthlyLimit.toString()
            )
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(
                if (existingBudget == null) {
                    "Set Monthly Budget"
                } else {
                    "Update Monthly Budget"
                }
            )
            .setView(dialogLayout)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val amount = amountInput.text
                        .toString()
                        .trim()
                        .toDoubleOrNull()

                    if (amount == null || amount <= 0) {
                        amountInput.error =
                            "Enter a valid amount"
                        return@setOnClickListener
                    }

                    val category =
                        categorySpinner.selectedItem.toString()

                    saveBudget(
                        category,
                        amount,
                        existingBudget?.id ?: 0
                    )

                    dialog.dismiss()
                }
        }

        dialog.show()
    }

    private fun saveBudget(
        category: String,
        amount: Double,
        budgetId: Int
    ) {

        databaseExecutor.execute {

            try {
                val budget = BudgetEntity(
                    id = budgetId,
                    category = category,
                    monthlyLimit = amount,
                    monthKey = monthKey
                )

                AppDatabase.getDatabase(applicationContext)
                    .budgetDao()
                    .insertBudget(budget)

                runOnUiThread {

                    Toast.makeText(
                        this,
                        "Budget saved successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadBudgets()
                }

            } catch (e: Exception) {

                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Unable to save budget: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun confirmDelete(budgetId: Int) {

        AlertDialog.Builder(this)
            .setTitle("Delete Budget")
            .setMessage(
                "Are you sure you want to delete this budget?"
            )
            .setPositiveButton("Delete") { _, _ ->

                databaseExecutor.execute {

                    try {
                        AppDatabase.getDatabase(applicationContext)
                            .budgetDao()
                            .deleteBudget(budgetId)

                        runOnUiThread {

                            Toast.makeText(
                                this,
                                "Budget deleted",
                                Toast.LENGTH_SHORT
                            ).show()

                            loadBudgets()
                        }

                    } catch (e: Exception) {

                        runOnUiThread {
                            Toast.makeText(
                                this,
                                "Unable to delete budget",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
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
