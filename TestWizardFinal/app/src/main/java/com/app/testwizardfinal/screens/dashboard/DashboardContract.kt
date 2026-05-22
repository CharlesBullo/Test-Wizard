package com.app.testwizardfinal.screens.dashboard

import com.app.testwizardfinal.data.TestResult

class DashboardContract {
    interface View {
        fun showLogoutMessage()
        fun showProfileScreen()
        fun displayUserInfo(name: String, email: String)
        fun showStartTest()
        fun showViewResults()
        fun updateStatistics(testsTaken: Int, avgScore: Int)
        fun showRecentTests(tests: List<TestResult>)
    }

    interface Model {
        fun logout()
        fun getUserInfo(): Pair<String, String>
        fun getStatistics(): Pair<Int, Int>
        fun getRecentTests(): List<TestResult>
        fun clearUserSession()
    }

    interface Presenter {
        fun onLogoutClicked()
        fun onProfileClicked()
        fun onStartTestClicked()
        fun onViewResultsClicked()
        fun loadUserInfo(name: String, email: String)
        fun loadDashboardData()
    }
}