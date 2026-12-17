package com.example.fintrack

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fintrack.data.database.AppDatabase
import com.example.fintrack.data.database.TransactionEntity
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class TransactionsActivity : AppCompatActivity() {

    private val databaseExecutor = Executors.newSingleThreadExecutor()
    private val amountFormat = DecimalFormat("#,##0.##")

    private lateinit var transactionListContainer: LinearLayout
    private lateinit var searchField: EditText
    private lateinit var typeSpinner: Spinner
    private lateinit var categorySpinner: Spinner
    private lateinit var sortSpinner: Spinner

    private var allTransactions: List<TransactionEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transactions)

        transactionListContainer =
            findViewById(R.id.transactionListContainer)

        searchField = findViewById(R.id.etSearchTransactions)
        typeSpinner = findViewById(R.id.spTypeFilter)
        categorySpinner = findViewById(R.id.spCategoryFilter)
        sortSpinner = findViewById(R.id.spSortTransactions)

        setupFilters()
        setupNavigation()
    }

    override fun onResume() {
        super.onResume()
        loadTransactions()
    }

    // BOTTOM NAVIGATION

    private fun setupNavigation() {
        BottomNavigationHelper.setup(this, "transactions")
    }

    // FILTER SETUP

    private fun setupFilters() {

        setupSpinner(
            typeSpinner,
            listOf("All Types", "Income", "Expense")
        )

        setupSpinner(
            categorySpinner,
            listOf("All Categories")
        )

        setupSpinner(
            sortSpinner,
            listOf(
                "Newest First",
                "Oldest First",
                "Highest Amount",
                "Lowest Amount"
            )
        )

        searchField.addTextChangedListener(
            object : android.text.TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    applyFilters()
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )

        val filterListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    applyFilters()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }

        typeSpinner.onItemSelectedListener = filterListener
        categorySpinner.onItemSelectedListener = filterListener
        sortSpinner.onItemSelectedListener = filterListener
    }

    private fun setupSpinner(
        spinner: Spinner,
        items: List<String>
    ) {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            items
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter
    }

    // LOAD TRANSACTIONS

    private fun loadTransactions() {

        databaseExecutor.execute {

            try {

                val dao = AppDatabase
                    .getDatabase(applicationContext)
                    .transactionDao()

                val transactions = dao.getAllTransactions()

                runOnUiThread {

                    allTransactions = transactions

                    updateCategoryFilter()
                    applyFilters()
                }

            } catch (e: Exception) {

                runOnUiThread {

                    Toast.makeText(
                        this,
                        "Unable to load transactions",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // CATEGORY FILTER

    private fun updateCategoryFilter() {

        val selectedCategory =
            categorySpinner.selectedItem?.toString()

        val categories = allTransactions
            .map { it.category }
            .distinct()
            .sorted()

        val categoryOptions =
            listOf("All Categories") + categories

        setupSpinner(
            categorySpinner,
            categoryOptions
        )

        val selectedPosition =
            categoryOptions.indexOf(selectedCategory)

        categorySpinner.setSelection(
            if (selectedPosition >= 0) selectedPosition else 0,
            false
        )
    }

    // APPLY SEARCH AND FILTERS

    private fun applyFilters() {

        val searchText = searchField.text
            .toString()
            .trim()
            .lowercase(Locale.getDefault())

        val selectedType =
            typeSpinner.selectedItem?.toString() ?: "All Types"

        val selectedCategory =
            categorySpinner.selectedItem?.toString()
                ?: "All Categories"

        val selectedSort =
            sortSpinner.selectedItem?.toString() ?: "Newest First"

        var filteredTransactions = allTransactions.filter { transaction ->

            val matchesSearch =
                transaction.category.lowercase(Locale.getDefault())
                    .contains(searchText) ||
                        transaction.description.lowercase(Locale.getDefault())
                            .contains(searchText)

            val matchesType =
                selectedType == "All Types" ||
                        transaction.type == selectedType

            val matchesCategory =
                selectedCategory == "All Categories" ||
                        transaction.category == selectedCategory

            matchesSearch && matchesType && matchesCategory
        }

        filteredTransactions = when (selectedSort) {

            "Oldest First" ->
                filteredTransactions.sortedBy { it.date }

            "Highest Amount" ->
                filteredTransactions.sortedByDescending { it.amount }

            "Lowest Amount" ->
                filteredTransactions.sortedBy { it.amount }

            else ->
                filteredTransactions.sortedByDescending { it.date }
        }

        showTransactions(filteredTransactions)
    }

    // DISPLAY TRANSACTIONS

    private fun showTransactions(
        transactions: List<TransactionEntity>
    ) {

        transactionListContainer.removeAllViews()

        if (transactions.isEmpty()) {

            val emptyMessage = TextView(this).apply {

                text = if (allTransactions.isEmpty()) {
                    "No transactions found.\nAdd your first transaction!"
                } else {
                    "No matching transactions found."
                }

                textSize = 15f
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.text_secondary))
                setPadding(dp(12), dp(40), dp(12), dp(40))
            }

            transactionListContainer.addView(emptyMessage)
            return
        }

        transactions.forEach { transaction ->

            val card = LinearLayout(this).apply {

                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(16), dp(16), dp(16))
                setBackgroundResource(R.drawable.bg_stat_card)
            }

            val categoryText = TextView(this).apply {

                text = transaction.category
                textSize = 17f
                setTextColor(getColor(R.color.text_primary))
                setTypeface(null, Typeface.BOLD)
            }

            val dateText = TextView(this).apply {

                text = SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
                ).format(Date(transaction.date))

                textSize = 12f
                setTextColor(getColor(R.color.text_secondary))
                setPadding(0, dp(5), 0, 0)
            }

            val descriptionText = TextView(this).apply {

                text = transaction.description.ifBlank {
                    "No description"
                }

                textSize = 13f
                setTextColor(getColor(R.color.text_secondary))
                setPadding(0, dp(5), 0, 0)
            }

            val amountText = TextView(this).apply {

                val isIncome = transaction.type == "Income"
                val sign = if (isIncome) "+" else "-"

                text =
                    "$sign Rs. ${amountFormat.format(transaction.amount)}"

                textSize = 16f
                setTypeface(null, Typeface.BOLD)

                setTextColor(
                    getColor(
                        if (isIncome) {
                            R.color.income_green
                        } else {
                            R.color.expense_red
                        }
                    )
                )

                setPadding(0, dp(8), 0, 0)
            }

            card.addView(categoryText)
            card.addView(dateText)
            card.addView(descriptionText)
            card.addView(amountText)

            // EDIT AND DELETE BUTTONS

            val buttonRow = LinearLayout(this).apply {

                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
                setPadding(0, dp(12), 0, 0)
            }

            val editButton = createActionButton(
                "Edit",
                getColor(R.color.primary)
            )

            editButton.setOnClickListener {
                editTransaction(transaction.id)
            }

            val deleteButton = createActionButton(
                "Delete",
                Color.parseColor("#D64545")
            )

            deleteButton.setOnClickListener {
                confirmDelete(transaction.id)
            }

            buttonRow.addView(editButton)

            val deleteParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(42)
            )

            deleteParams.marginStart = dp(8)

            buttonRow.addView(
                deleteButton,
                deleteParams
            )

            card.addView(buttonRow)

            val cardParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            cardParams.bottomMargin = dp(14)

            transactionListContainer.addView(
                card,
                cardParams
            )
        }
    }

    // ACTION BUTTON DESIGN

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

    // EDIT TRANSACTION

    private fun editTransaction(transactionId: Int) {

        val intent = Intent(
            this,
            AddTransactionActivity::class.java
        )

        intent.putExtra(
            "transaction_id",
            transactionId
        )

        startActivity(intent)
    }

    // DELETE CONFIRMATION

    private fun confirmDelete(transactionId: Int) {

        AlertDialog.Builder(this)
            .setTitle("Delete Transaction")
            .setMessage(
                "Are you sure you want to delete this transaction?"
            )
            .setPositiveButton("Delete") { _, _ ->
                deleteTransaction(transactionId)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // DELETE FROM DATABASE

    private fun deleteTransaction(transactionId: Int) {

        databaseExecutor.execute {

            try {

                val dao = AppDatabase
                    .getDatabase(applicationContext)
                    .transactionDao()

                dao.deleteTransaction(transactionId)

                runOnUiThread {

                    Toast.makeText(
                        this,
                        "Transaction deleted",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadTransactions()
                }

            } catch (e: Exception) {

                runOnUiThread {

                    Toast.makeText(
                        this,
                        "Unable to delete transaction",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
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
