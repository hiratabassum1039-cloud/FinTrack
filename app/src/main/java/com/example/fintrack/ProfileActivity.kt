
package com.example.fintrack

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class ProfileActivity : AppCompatActivity() {

    private val preferences by lazy {
        getSharedPreferences("FinTrackPreferences", MODE_PRIVATE)
    }

    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    private lateinit var tvProfileInitial: TextView
    private lateinit var tvSelectedCurrency: TextView
    private lateinit var tvSelectedTheme: TextView

    private val currencies = arrayOf(
        "Pakistani Rupee (PKR)",
        "US Dollar (USD)",
        "British Pound (GBP)",
        "Euro (EUR)",
        "UAE Dirham (AED)"
    )

    private val currencyCodes = arrayOf(
        "PKR", "USD", "GBP", "EUR", "AED"
    )

    private val themes = arrayOf(
        "System Default",
        "Light",
        "Dark"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        bindViews()
        loadProfile()
        setupClickListeners()
        setupNavigation()
    }

    private fun bindViews() {
        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileEmail = findViewById(R.id.tvProfileEmail)
        tvProfileInitial = findViewById(R.id.tvProfileInitial)
        tvSelectedCurrency = findViewById(R.id.tvSelectedCurrency)
        tvSelectedTheme = findViewById(R.id.tvSelectedTheme)
    }

    private fun loadProfile() {

        val name = preferences.getString(
            "profile_name",
            "FinTrack User"
        ) ?: "FinTrack User"

        val email = preferences.getString(
            "profile_email",
            ""
        ) ?: ""

        val currency = preferences.getString(
            "currency",
            "PKR"
        ) ?: "PKR"

        val theme = preferences.getString(
            "theme",
            "System Default"
        ) ?: "System Default"

        tvProfileName.text = name

        tvProfileEmail.text = if (email.isBlank()) {
            "Add your email address"
        } else {
            email
        }

        tvProfileInitial.text = name.firstOrNull()
            ?.uppercase() ?: "U"

        val currencyIndex = currencyCodes.indexOf(currency)

        tvSelectedCurrency.text =
            if (currencyIndex >= 0) {
                currencies[currencyIndex]
            } else {
                currencies[0]
            }

        tvSelectedTheme.text = theme
    }

    private fun setupClickListeners() {

        findViewById<View>(R.id.btnEditProfile)
            .setOnClickListener {
                showEditProfileDialog()
            }

        findViewById<View>(R.id.rowPersonalInfo)
            .setOnClickListener {
                showEditProfileDialog()
            }

        findViewById<View>(R.id.rowCurrency)
            .setOnClickListener {
                showCurrencyDialog()
            }

        findViewById<View>(R.id.rowTheme)
            .setOnClickListener {
                showThemeDialog()
            }

        findViewById<View>(R.id.rowAbout)
            .setOnClickListener {
                showAboutDialog()
            }
    }

    private fun showEditProfileDialog() {

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }

        val nameInput = EditText(this).apply {
            hint = "Enter your name"
            setSingleLine(true)
            setText(
                preferences.getString(
                    "profile_name",
                    "FinTrack User"
                )
            )
        }

        val emailInput = EditText(this).apply {
            hint = "Enter your email"
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setText(
                preferences.getString(
                    "profile_email",
                    ""
                )
            )
        }

        container.addView(nameInput)

        val emailParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        emailParams.topMargin = dp(12)
        container.addView(emailInput, emailParams)

        AlertDialog.Builder(this)
            .setTitle("Personal Information")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->

                val name = nameInput.text.toString().trim()
                val email = emailInput.text.toString().trim()

                if (name.isBlank()) {
                    Toast.makeText(
                        this,
                        "Please enter your name",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                if (email.isNotBlank() &&
                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email).matches()
                ) {
                    Toast.makeText(
                        this,
                        "Please enter a valid email",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                preferences.edit()
                    .putString("profile_name", name)
                    .putString("profile_email", email)
                    .apply()

                loadProfile()

                Toast.makeText(
                    this,
                    "Profile updated",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCurrencyDialog() {

        val currentCurrency = preferences.getString(
            "currency",
            "PKR"
        ) ?: "PKR"

        val selectedIndex =
            currencyCodes.indexOf(currentCurrency).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle("Select Currency")
            .setSingleChoiceItems(
                currencies,
                selectedIndex
            ) { dialog, which ->

                val selectedCurrency = currencyCodes[which]

                preferences.edit()
                    .putString("currency", selectedCurrency)
                    .apply()

                loadProfile()
                dialog.dismiss()

                Toast.makeText(
                    this,
                    "Currency preference saved",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showThemeDialog() {

        val currentTheme = preferences.getString(
            "theme",
            "System Default"
        ) ?: "System Default"

        val selectedIndex =
            themes.indexOf(currentTheme).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle("Choose Appearance")
            .setSingleChoiceItems(
                themes,
                selectedIndex
            ) { dialog, which ->

                val selectedTheme = themes[which]

                preferences.edit()
                    .putString("theme", selectedTheme)
                    .apply()

                when (selectedTheme) {
                    "Light" -> {
                        AppCompatDelegate.setDefaultNightMode(
                            AppCompatDelegate.MODE_NIGHT_NO
                        )
                    }

                    "Dark" -> {
                        AppCompatDelegate.setDefaultNightMode(
                            AppCompatDelegate.MODE_NIGHT_YES
                        )
                    }

                    else -> {
                        AppCompatDelegate.setDefaultNightMode(
                            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                        )
                    }
                }

                loadProfile()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAboutDialog() {

        AlertDialog.Builder(this)
            .setTitle("About FinTrack")
            .setMessage(
                "FinTrack\n\n" +
                        "Your Personal Finance Manager\n\n" +
                        "Manage your income, expenses, " +
                        "transactions and monthly budgets " +
                        "in one place.\n\n" +
                        "Version 1.0"
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun setupNavigation() {
        BottomNavigationHelper.setup(this, "profile")
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}
