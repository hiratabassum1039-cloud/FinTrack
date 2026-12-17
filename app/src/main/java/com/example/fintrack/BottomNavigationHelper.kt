package com.example.fintrack

import android.content.Intent
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

object BottomNavigationHelper {

    @Suppress("DEPRECATION")
    fun setup(
        activity: AppCompatActivity,
        selectedTab: String
    ) {
        val tabs = listOf(
            Triple("home", R.id.navHome, MainActivity::class.java),
            Triple("transactions", R.id.navTransactions, TransactionsActivity::class.java),
            Triple("budgets", R.id.navBudgets, BudgetActivity::class.java),
            Triple("profile", R.id.navProfile, ProfileActivity::class.java)
        )

        val primaryColor = ContextCompat.getColor(activity, R.color.primary)
        val secondaryColor = ContextCompat.getColor(activity, R.color.text_secondary)

        tabs.forEach { (tabName, viewId, destination) ->

            val tab = activity.findViewById<LinearLayout>(viewId)
                ?: return@forEach

            val iconId = when (tabName) {
                "home" -> R.id.ivNavHome
                "transactions" -> R.id.ivNavTransactions
                "budgets" -> R.id.ivNavBudgets
                else -> R.id.ivNavProfile
            }

            val icon = tab.findViewById<ImageView>(iconId)
            val isSelected = tabName == selectedTab

            icon?.setColorFilter(if (isSelected) primaryColor else secondaryColor)

            tab.setOnClickListener {
                if (tabName != selectedTab) {
                    val intent = Intent(activity, destination).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    activity.startActivity(intent)
                    activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                }
            }
        }
    }
}
