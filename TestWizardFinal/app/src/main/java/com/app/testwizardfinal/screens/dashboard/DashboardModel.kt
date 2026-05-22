package com.app.testwizardfinal.screens.dashboard

import android.content.Context
import android.content.SharedPreferences
import com.app.testwizardfinal.app.CustomApp
import com.app.testwizardfinal.data.TestResult

class DashboardModel(private val app: CustomApp) : DashboardContract.Model {

    private val sharedPreferences: SharedPreferences = app.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)

    override fun logout() {
        clearUserSession()
    }

    override fun getUserInfo(): Pair<String, String> {
        val name = sharedPreferences.getString("user_name", "Guest User") ?: "Guest User"
        val email = sharedPreferences.getString("user_email", "guest@example.com") ?: "guest@example.com"
        return Pair(name, email)
    }

    override fun getStatistics(): Pair<Int, Int> {
        val testsTaken = sharedPreferences.getInt("tests_taken", 0)
        val avgScore = sharedPreferences.getInt("avg_score", 0)
        return Pair(testsTaken, avgScore)
    }

    override fun getRecentTests(): List<TestResult> {
        return emptyList()
    }

    override fun clearUserSession() {
        val editor = sharedPreferences.edit()
        editor.putBoolean("is_logged_in", false)
        editor.apply()
    }
}