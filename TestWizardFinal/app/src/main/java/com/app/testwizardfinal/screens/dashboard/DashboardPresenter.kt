package com.app.testwizardfinal.screens.dashboard

class DashboardPresenter(
    private val view: DashboardContract.View,
    private val model: DashboardContract.Model
) : DashboardContract.Presenter {

    override fun onLogoutClicked() {
        model.logout()
        view.showLogoutMessage()
    }

    override fun onProfileClicked() {
        view.showProfileScreen()
    }

    override fun onStartTestClicked() {
        view.showStartTest()
    }

    override fun onViewResultsClicked() {
        view.showViewResults()
    }

    override fun loadUserInfo(name: String, email: String) {
        view.displayUserInfo(name, email)
    }

    override fun loadDashboardData() {
        val (testsTaken, avgScore) = model.getStatistics()
        view.updateStatistics(testsTaken, avgScore)

        val recentTests = model.getRecentTests()
        view.showRecentTests(recentTests)
    }
}