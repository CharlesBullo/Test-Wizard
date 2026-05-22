package com.app.testwizardfinal.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class TestDatabaseHelper(private val context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("TestResults", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Save a test result
    fun saveTestResult(result: TestResult) {
        val allResults = getAllTestResults().toMutableList()
        allResults.add(0, result) // Add to beginning (most recent first)

        val json = gson.toJson(allResults)
        sharedPreferences.edit().putString("test_results", json).apply()

        // Update statistics
        updateStatistics(result)
    }

    // Get all test results
    fun getAllTestResults(): List<TestResult> {
        val json = sharedPreferences.getString("test_results", "[]")
        val type = object : TypeToken<List<TestResult>>() {}.type
        return gson.fromJson(json, type)
    }

    // Get recent test results (limit)
    fun getRecentTestResults(limit: Int = 5): List<TestResult> {
        return getAllTestResults().take(limit)
    }

    // Get test history with statistics
    fun getTestHistory(): TestHistory {
        val results = getAllTestResults()

        if (results.isEmpty()) {
            return TestHistory(0, 0, 0, 0, emptyList())
        }

        val totalTests = results.size
        val averageScore = results.map { it.score }.average().toInt()
        val highestScore = results.maxOfOrNull { it.score } ?: 0
        val lowestScore = results.minOfOrNull { it.score } ?: 0

        return TestHistory(
            totalTestsTaken = totalTests,
            averageScore = averageScore,
            highestScore = highestScore,
            lowestScore = lowestScore,
            recentTests = results.take(5)
        )
    }

    // Update overall statistics
    private fun updateStatistics(result: TestResult) {
        val history = getTestHistory()
        val appPrefs = context.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)

        val editor = appPrefs.edit()
        editor.putInt("tests_taken", history.totalTestsTaken)
        editor.putInt("avg_score", history.averageScore)
        editor.apply()
    }

    // Clear all test results (for testing)
    fun clearAllResults() {
        sharedPreferences.edit().remove("test_results").apply()
    }

    // Get test results by category
    fun getResultsByTestName(testName: String): List<TestResult> {
        return getAllTestResults().filter { it.testName == testName }
    }

    // Get best score for a specific test
    fun getBestScoreForTest(testName: String): Int? {
        return getResultsByTestName(testName).maxOfOrNull { it.score }
    }

    // Get average score for a specific test
    fun getAverageScoreForTest(testName: String): Int {
        val results = getResultsByTestName(testName)
        return if (results.isNotEmpty()) {
            results.map { it.score }.average().toInt()
        } else {
            0
        }
    }
}