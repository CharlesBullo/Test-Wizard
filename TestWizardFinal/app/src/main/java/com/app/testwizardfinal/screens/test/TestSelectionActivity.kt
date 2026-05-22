package com.app.testwizardfinal.screens.test

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import com.app.testwizardfinal.R
import com.app.testwizardfinal.data.TestCategory
import com.google.android.material.button.MaterialButton

class TestSelectionActivity : Activity() {

    private lateinit var testCategories: List<TestCategory>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test_selection)

        setupClickListeners()
        loadTestCategories()
        displayTestCategories()
    }

    private fun setupClickListeners() {
        findViewById<MaterialButton>(R.id.buttonMenu).setOnClickListener {
            finish()
        }
    }

    private fun loadTestCategories() {
        testCategories = listOf(
            TestCategory(
                id = 1,
                name = "Mathematics",
                description = "Test your math skills including algebra, geometry, and more",
                icon = "📐",
                questionCount = 10,
                timeLimit = 15,
                difficulty = "Medium"
            ),
            TestCategory(
                id = 2,
                name = "Science",
                description = "Physics, Chemistry, and Biology fundamentals",
                icon = "🔬",
                questionCount = 10,
                timeLimit = 15,
                difficulty = "Medium"
            ),
            TestCategory(
                id = 3,
                name = "English",
                description = "Grammar, vocabulary, and comprehension",
                icon = "📚",
                questionCount = 10,
                timeLimit = 12,
                difficulty = "Easy"
            ),
            TestCategory(
                id = 4,
                name = "History",
                description = "World history and important events",
                icon = "🏛️",
                questionCount = 10,
                timeLimit = 15,
                difficulty = "Hard"
            ),
            TestCategory(
                id = 5,
                name = "Computer Science",
                description = "Programming concepts and IT fundamentals",
                icon = "💻",
                questionCount = 10,
                timeLimit = 20,
                difficulty = "Hard"
            )
        )
    }

    private fun displayTestCategories() {
        val container = findViewById<LinearLayout>(R.id.testCategoriesContainer)
        val inflater = LayoutInflater.from(this)

        for (test in testCategories) {
            val testView = inflater.inflate(R.layout.item_test_category, container, false)

            testView.findViewById<TextView>(R.id.testIcon).text = test.icon
            testView.findViewById<TextView>(R.id.testName).text = test.name
            testView.findViewById<TextView>(R.id.testDescription).text = test.description
            testView.findViewById<TextView>(R.id.questionCount).text = "${test.questionCount} questions"
            testView.findViewById<TextView>(R.id.timeLimit).text = "${test.timeLimit} min"

            // Set difficulty badge color
            val difficultyBadge = testView.findViewById<TextView>(R.id.difficultyBadge)
            difficultyBadge.text = test.difficulty
            when (test.difficulty) {
                "Easy" -> difficultyBadge.setBackgroundColor(resources.getColor(android.R.color.holo_green_dark))
                "Medium" -> difficultyBadge.setBackgroundColor(resources.getColor(android.R.color.holo_orange_dark))
                "Hard" -> difficultyBadge.setBackgroundColor(resources.getColor(android.R.color.holo_red_dark))
            }

            testView.findViewById<MaterialButton>(R.id.btnStartTest).setOnClickListener {
                startTest(test)
            }

            container.addView(testView)
        }
    }

    private fun startTest(test: TestCategory) {
        val intent = Intent(this, TestTakingActivity::class.java)
        intent.putExtra("test_id", test.id)
        intent.putExtra("test_name", test.name)
        intent.putExtra("question_count", test.questionCount)
        intent.putExtra("time_limit", test.timeLimit)
        startActivity(intent)
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
}