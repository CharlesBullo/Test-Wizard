package com.app.testwizardfinal.screens.dashboard

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import com.app.testwizardfinal.R
import com.app.testwizardfinal.app.CustomApp
import com.app.testwizardfinal.data.TestDatabaseHelper
import com.app.testwizardfinal.data.TestResult
import com.app.testwizardfinal.screens.login.LoginActivity
import com.app.testwizardfinal.screens.profile.view.ViewProfileActivity
import com.app.testwizardfinal.screens.test.TestSelectionActivity
import com.app.testwizardfinal.utils.toast
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class DashboardActivity : Activity(), DashboardContract.View {
    lateinit var presenter: DashboardPresenter
    private var menuDialog: AlertDialog? = null
    private lateinit var databaseHelper: TestDatabaseHelper
    private lateinit var recentTestsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        databaseHelper = TestDatabaseHelper(this)
        recentTestsContainer = findViewById(R.id.linearLayoutRecentTests)

        val app: CustomApp = (application as CustomApp)
        val model = DashboardModel(app)
        presenter = DashboardPresenter(this, model)

        setupClickListeners()
        loadUserData()
        presenter.loadDashboardData()
        loadRecentTests()
    }

    private fun loadUserData() {
        val sharedPref = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val userName = sharedPref.getString("user_name", "User") ?: "User"
        val userEmail = sharedPref.getString("user_email", "") ?: ""
        presenter.loadUserInfo(userName, userEmail)
    }

    private fun setupClickListeners() {
        findViewById<MaterialButton>(R.id.buttonMenu).setOnClickListener {
            showMenuDialog()
        }

        findViewById<MaterialButton>(R.id.buttonStartTest).setOnClickListener {
            presenter.onStartTestClicked()
        }

        findViewById<MaterialButton>(R.id.buttonViewResults).setOnClickListener {
            presenter.onViewResultsClicked()
        }
    }

    private fun loadRecentTests() {
        val recentTests = databaseHelper.getRecentTestResults(5)
        showRecentTests(recentTests)
    }

    override fun showRecentTests(tests: List<TestResult>) {
        recentTestsContainer.removeAllViews()

        if (tests.isEmpty()) {
            // Show empty state
            val emptyView = layoutInflater.inflate(R.layout.item_empty_tests, recentTestsContainer, false)
            recentTestsContainer.addView(emptyView)
            return
        }

        for (test in tests) {
            val testView = layoutInflater.inflate(R.layout.item_recent_test, recentTestsContainer, false)

            val testNameText = testView.findViewById<TextView>(R.id.textviewTestName)
            val testScoreText = testView.findViewById<TextView>(R.id.textviewTestScore)
            val testDateText = testView.findViewById<TextView>(R.id.textviewTestDate)
            val viewDetailsBtn = testView.findViewById<MaterialButton>(R.id.btnViewDetails)

            testNameText.text = test.testName
            testScoreText.text = "${test.score}%"
            testDateText.text = test.date

            // Color code the score
            when {
                test.score >= 90 -> testScoreText.setTextColor(resources.getColor(android.R.color.holo_green_dark))
                test.score >= 70 -> testScoreText.setTextColor(resources.getColor(android.R.color.holo_orange_dark))
                else -> testScoreText.setTextColor(resources.getColor(android.R.color.holo_red_dark))
            }

            // Store test result for click listener
            testView.tag = test

            testView.setOnClickListener {
                showTestResultDetails(test)
            }

            viewDetailsBtn.setOnClickListener {
                showTestResultDetails(test)
            }

            recentTestsContainer.addView(testView)
        }
    }

    private fun showTestResultDetails(test: TestResult) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_test_result_details, null)

        val testNameText = dialogView.findViewById<TextView>(R.id.testNameText)
        val scoreText = dialogView.findViewById<TextView>(R.id.scoreText)
        val scorePercentage = dialogView.findViewById<TextView>(R.id.scorePercentage)
        val correctCountText = dialogView.findViewById<TextView>(R.id.correctCountText)
        val dateText = dialogView.findViewById<TextView>(R.id.dateText)
        val timeText = dialogView.findViewById<TextView>(R.id.timeText)
        val messageText = dialogView.findViewById<TextView>(R.id.messageText)
        val btnClose = dialogView.findViewById<MaterialButton>(R.id.btnClose)
        val btnViewFullDetails = dialogView.findViewById<MaterialButton>(R.id.btnViewFullDetails)

        testNameText.text = test.testName
        scoreText.text = "${test.score}"
        scorePercentage.text = "%"
        correctCountText.text = "✅ ${test.correctAnswers}/${test.totalQuestions} correct"
        dateText.text = "📅 ${test.date}"
        timeText.text = "⏱️ ${test.timeSpent} minutes"

        val message = when {
            test.score >= 90 -> "Excellent work! 🎉"
            test.score >= 70 -> "Good job! 👏"
            test.score >= 50 -> "Keep practicing! 💪"
            else -> "Need more practice! 📚"
        }
        messageText.text = message

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        btnViewFullDetails.setOnClickListener {
            dialog.dismiss()
            showDetailedAnswers(test)
        }

        dialog.show()
    }

    private fun showDetailedAnswers(test: TestResult) {
        // For now, show a message since we need to load the actual questions
        // In production, you'd load the questions and show which ones were wrong
        Toast.makeText(this, "Detailed answers feature coming soon!", Toast.LENGTH_LONG).show()
    }

    private fun showMenuDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_menu, null)

        menuDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        menuDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<View>(R.id.menuClose).setOnClickListener {
            menuDialog?.dismiss()
        }

        val menuItems = arrayOf("Profile", "Statistics", "Settings", "Logout")

        val listView = dialogView.findViewById<ListView>(R.id.listViewMenu)

        val adapter = ArrayAdapter<String>(
            this,
            android.R.layout.simple_list_item_1,
            menuItems
        )

        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            when (position) {
                0 -> {
                    menuDialog?.dismiss()
                    startActivity(Intent(this, ViewProfileActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                }
                1 -> {
                    menuDialog?.dismiss()
                    showStatisticsDialog()
                }
                2 -> {
                    menuDialog?.dismiss()
                    toast("Settings coming soon!")
                }
                3 -> {
                    menuDialog?.dismiss()
                    presenter.onLogoutClicked()
                }
            }
        }

        menuDialog?.show()
    }

    private fun showStatisticsDialog() {
        val history = databaseHelper.getTestHistory()

        val dialogView = layoutInflater.inflate(R.layout.dialog_statistics, null)

        val totalTestsText = dialogView.findViewById<TextView>(R.id.totalTestsText)
        val avgScoreText = dialogView.findViewById<TextView>(R.id.avgScoreText)
        val highestScoreText = dialogView.findViewById<TextView>(R.id.highestScoreText)
        val lowestScoreText = dialogView.findViewById<TextView>(R.id.lowestScoreText)

        totalTestsText.text = history.totalTestsTaken.toString()
        avgScoreText.text = "${history.averageScore}%"
        highestScoreText.text = "${history.highestScore}%"
        lowestScoreText.text = "${history.lowestScore}%"

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<MaterialButton>(R.id.btnClose).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun showLogoutMessage() {
        toast("Logging out...")
        val sharedPref = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putBoolean("is_logged_in", false)
        editor.apply()

        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun showProfileScreen() {
        // Handled in menu click
    }

    override fun displayUserInfo(name: String, email: String) {
        findViewById<TextView>(R.id.textviewUserName).text = name
        findViewById<TextView>(R.id.textviewUserEmail).text = email
    }

    override fun showStartTest() {
        startActivity(Intent(this, TestSelectionActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun showViewResults() {
        // Show all test results
        val allResults = databaseHelper.getAllTestResults()
        if (allResults.isEmpty()) {
            toast("No test results yet! Take a test first. 📝")
        } else {
            showRecentTests(allResults)
            toast("Showing all ${allResults.size} test results")
        }
    }

    override fun updateStatistics(testsTaken: Int, avgScore: Int) {
        findViewById<TextView>(R.id.textviewTestsTaken).text = testsTaken.toString()
        findViewById<TextView>(R.id.textviewAvgScore).text = "$avgScore%"
    }
}