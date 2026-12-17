package com.example.fintrack

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fintrack.data.database.AppDatabase
import com.example.fintrack.data.database.TransactionEntity
import java.util.concurrent.Executors

class AddTransactionActivity : AppCompatActivity() {

    private val databaseExecutor = Executors.newSingleThreadExecutor()

    private lateinit var amountInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var typeGroup: RadioGroup
    private lateinit var categorySpinner: Spinner
    private lateinit var saveButton: Button

    private var transactionId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        amountInput = findViewById(R.id.etAmount)
        descriptionInput = findViewById(R.id.etDescription)
        typeGroup = findViewById(R.id.rgTransactionType)
        categorySpinner = findViewById(R.id.spCategory)
        saveButton = findViewById(R.id.btnSaveTransaction)

        transactionId = intent.getIntExtra("transaction_id", -1)

        if (transactionId != -1) {
            saveButton.text = "Update Transaction"
            loadTransactionForEditing()
        }

        saveButton.setOnClickListener {
            saveTransaction()
        }

        findViewById<Button>(R.id.btnCancelTransaction).setOnClickListener {
            @Suppress("DEPRECATION")
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    private fun loadTransactionForEditing() {
        databaseExecutor.execute {
            try {
                val dao = AppDatabase.getDatabase(applicationContext)
                    .transactionDao()

                val transaction = dao.getTransactionById(transactionId)

                runOnUiThread {
                    if (transaction == null) {
                        Toast.makeText(
                            this,
                            "Transaction not found",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                        return@runOnUiThread
                    }

                    amountInput.setText(transaction.amount.toString())
                    descriptionInput.setText(transaction.description)

                    typeGroup.check(
                        if (transaction.type == "Income") {
                            R.id.rbIncome
                        } else {
                            R.id.rbExpense
                        }
                    )

                    val position = (0 until categorySpinner.count)
                        .firstOrNull {
                            categorySpinner.getItemAtPosition(it).toString() ==
                                    transaction.category
                        }

                    if (position != null) {
                        categorySpinner.setSelection(position)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Unable to load transaction",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun saveTransaction() {
        val amountText = amountInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val amount = amountText.toDoubleOrNull()

        if (amount == null || amount <= 0) {
            amountInput.error = "Enter a valid amount"
            return
        }

        if (typeGroup.checkedRadioButtonId == -1) {
            Toast.makeText(
                this,
                "Select transaction type",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val type = if (
            typeGroup.checkedRadioButtonId == R.id.rbExpense
        ) {
            "Expense"
        } else {
            "Income"
        }

        val category = categorySpinner.selectedItem.toString()

        saveButton.isEnabled = false

        databaseExecutor.execute {
            try {
                val dao = AppDatabase.getDatabase(applicationContext)
                    .transactionDao()

                if (transactionId == -1) {
                    val transaction = TransactionEntity(
                        amount = amount,
                        type = type,
                        category = category,
                        description = description
                    )

                    dao.insertTransaction(transaction)
                } else {
                    val oldTransaction =
                        dao.getTransactionById(transactionId)

                    if (oldTransaction == null) {
                        throw Exception("Transaction not found")
                    }

                    val updatedTransaction = oldTransaction.copy(
                        amount = amount,
                        type = type,
                        category = category,
                        description = description
                    )

                    dao.updateTransaction(updatedTransaction)
                }

                runOnUiThread {
                    Toast.makeText(
                        this,
                        if (transactionId == -1) {
                            "Transaction saved successfully!"
                        } else {
                            "Transaction updated successfully!"
                        },
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    saveButton.isEnabled = true

                    Toast.makeText(
                        this,
                        "Unable to save: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onDestroy() {
        databaseExecutor.shutdown()
        super.onDestroy()
    }
}
