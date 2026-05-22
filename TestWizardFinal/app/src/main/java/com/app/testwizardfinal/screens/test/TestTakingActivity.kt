package com.app.testwizardfinal.screens.test

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.*
import com.app.testwizardfinal.R
import com.app.testwizardfinal.data.Question
import com.app.testwizardfinal.data.TestDatabaseHelper
import com.app.testwizardfinal.data.TestResult
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class TestTakingActivity : Activity() {

    private lateinit var testName: String
    private lateinit var timer: CountDownTimer
    private var timeLimitInMinutes: Int = 0
    private var currentQuestionIndex = 0
    private val userAnswers = mutableMapOf<Int, Int>()
    private lateinit var questions: List<Question>
    private lateinit var databaseHelper: TestDatabaseHelper
    private var startTime: Long = 0

    // UI Components
    private lateinit var testTitle: TextView
    private lateinit var timerText: TextView
    private lateinit var questionCounter: TextView
    private lateinit var questionText: TextView
    private lateinit var optionsGroup: RadioGroup
    private lateinit var btnPrevious: MaterialButton
    private lateinit var btnNext: MaterialButton
    private lateinit var btnSubmit: MaterialButton

    private val optionRadios = mutableListOf<RadioButton>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test_taking)

        databaseHelper = TestDatabaseHelper(this)
        startTime = System.currentTimeMillis()

        // Get test info from intent
        val testId = intent.getIntExtra("test_id", 1)
        testName = intent.getStringExtra("test_name") ?: "Test"
        val questionCount = intent.getIntExtra("question_count", 10)
        timeLimitInMinutes = intent.getIntExtra("time_limit", 15)

        // Load questions for this test
        loadQuestions(testId)

        // Initialize UI components
        initUI()

        // Start the timer
        startTimer()

        // Display first question
        displayQuestion()
    }

    private fun loadQuestions(testId: Int) {
        questions = when (testId) {
            1 -> getMathematicsQuestions()
            2 -> getScienceQuestions()
            3 -> getEnglishQuestions()
            4 -> getHistoryQuestions()
            5 -> getComputerScienceQuestions()
            else -> getMathematicsQuestions()
        }

        // Log to check if questions loaded
        android.util.Log.d("TestTaking", "Loaded ${questions.size} questions for test ID: $testId")
    }

    private fun initUI() {
        testTitle = findViewById(R.id.testTitle)
        timerText = findViewById(R.id.timerText)
        questionCounter = findViewById(R.id.questionCounter)
        questionText = findViewById(R.id.questionText)
        optionsGroup = findViewById(R.id.optionsGroup)
        btnPrevious = findViewById(R.id.btnPrevious)
        btnNext = findViewById(R.id.btnNext)
        btnSubmit = findViewById(R.id.btnSubmit)

        testTitle.text = testName

        btnPrevious.setOnClickListener { previousQuestion() }
        btnNext.setOnClickListener { nextQuestion() }
        btnSubmit.setOnClickListener { submitTest() }
    }

    private fun startTimer() {
        val totalTimeInMillis = timeLimitInMinutes * 60 * 1000L

        timer = object : CountDownTimer(totalTimeInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) -
                        TimeUnit.MINUTES.toSeconds(minutes)

                timerText.text = String.format("%02d:%02d", minutes, seconds)

                if (minutes == 0L && seconds <= 60) {
                    timerText.setTextColor(resources.getColor(android.R.color.holo_red_dark))
                }
            }

            override fun onFinish() {
                timerText.text = "00:00"
                Toast.makeText(this@TestTakingActivity, "Time's up! Submitting test...", Toast.LENGTH_LONG).show()
                submitTest()
            }
        }.start()
    }

    private fun displayQuestion() {
        if (currentQuestionIndex >= questions.size) {
            return
        }

        val question = questions[currentQuestionIndex]
        questionText.text = question.text
        questionCounter.text = "${currentQuestionIndex + 1}/${questions.size}"

        // Clear previous options
        optionsGroup.removeAllViews()
        optionRadios.clear()

        // Create radio buttons for each option
        for (i in question.options.indices) {
            val radioButton = RadioButton(this)
            radioButton.id = i
            radioButton.text = question.options[i]
            radioButton.textSize = 14f
            radioButton.setPadding(16, 12, 16, 12)

            // Set checked if user has answered this question before
            if (userAnswers.containsKey(currentQuestionIndex) && userAnswers[currentQuestionIndex] == i) {
                radioButton.isChecked = true
            }

            radioButton.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    userAnswers[currentQuestionIndex] = i
                }
            }

            optionsGroup.addView(radioButton)
            optionRadios.add(radioButton)
        }

        updateButtons()
    }

    private fun updateButtons() {
        btnPrevious.isEnabled = currentQuestionIndex > 0

        if (currentQuestionIndex == questions.size - 1) {
            btnNext.visibility = android.view.View.GONE
            btnSubmit.visibility = android.view.View.VISIBLE
        } else {
            btnNext.visibility = android.view.View.VISIBLE
            btnSubmit.visibility = android.view.View.GONE
        }
    }

    private fun previousQuestion() {
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--
            displayQuestion()
        }
    }

    private fun nextQuestion() {
        if (currentQuestionIndex < questions.size - 1) {
            if (!userAnswers.containsKey(currentQuestionIndex)) {
                Toast.makeText(this, "Please answer the current question before proceeding", Toast.LENGTH_SHORT).show()
                return
            }
            currentQuestionIndex++
            displayQuestion()
        }
    }

    private fun submitTest() {
        timer.cancel()

        // Check if all questions are answered
        val unansweredCount = questions.indices.count { !userAnswers.containsKey(it) }
        if (unansweredCount > 0) {
            Toast.makeText(this, "You have $unansweredCount unanswered questions. Submit anyway?", Toast.LENGTH_LONG).show()
        }

        // Calculate score
        var correctAnswers = 0
        val answerDetails = mutableMapOf<Int, Int>()

        for (i in questions.indices) {
            val userAnswer = userAnswers[i]
            val correctAnswer = questions[i].correctAnswer
            answerDetails[i] = userAnswer ?: -1

            if (userAnswer != null && userAnswer == correctAnswer) {
                correctAnswers++
            }
        }

        val score = (correctAnswers * 100) / questions.size
        val timeSpent = ((System.currentTimeMillis() - startTime) / (1000 * 60)).toInt()
        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        val date = dateFormat.format(Date())

        // Create and save test result
        val testResult = TestResult(
            testName = testName,
            score = score,
            correctAnswers = correctAnswers,
            totalQuestions = questions.size,
            date = date,
            timeSpent = timeSpent,
            answers = answerDetails
        )

        // Save to database
        databaseHelper.saveTestResult(testResult)

        // Show result dialog
        showResultDialog(score, correctAnswers, questions.size, timeSpent)
    }

    private fun showResultDialog(score: Int, correctAnswers: Int, totalQuestions: Int, timeSpent: Int) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_test_result, null)

        val scoreText = dialogView.findViewById<TextView>(R.id.scoreText)
        val messageText = dialogView.findViewById<TextView>(R.id.messageText)
        val detailsText = dialogView.findViewById<TextView>(R.id.detailsText)
        val btnFinish = dialogView.findViewById<MaterialButton>(R.id.btnFinish)
        val btnViewDetails = dialogView.findViewById<MaterialButton>(R.id.btnViewDetails)

        scoreText.text = "$score%"

        val message = when {
            score >= 90 -> "Excellent! 🎉"
            score >= 70 -> "Good job! 👏"
            score >= 50 -> "Not bad! Keep practicing 💪"
            else -> "Need more practice! 📚"
        }
        messageText.text = message

        detailsText.text = "You got $correctAnswers out of $totalQuestions questions correct."

        val dialog = android.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnFinish.setOnClickListener {
            dialog.dismiss()
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        btnViewDetails.setOnClickListener {
            dialog.dismiss()
            showDetailedAnswers()
        }

        dialog.show()
    }

    private fun showDetailedAnswers() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_detailed_answers, null)
        val container = dialogView.findViewById<LinearLayout>(R.id.answersContainer)
        val btnClose = dialogView.findViewById<MaterialButton>(R.id.btnClose)

        for (i in questions.indices) {
            val question = questions[i]
            val userAnswer = userAnswers[i]
            val isCorrect = userAnswer != null && userAnswer == question.correctAnswer

            val answerView = layoutInflater.inflate(R.layout.item_detailed_answer, null)

            val statusIcon = answerView.findViewById<TextView>(R.id.statusIcon)
            val questionText = answerView.findViewById<TextView>(R.id.questionText)
            val yourAnswerText = answerView.findViewById<TextView>(R.id.yourAnswerText)
            val correctAnswerText = answerView.findViewById<TextView>(R.id.correctAnswerText)
            val explanationText = answerView.findViewById<TextView>(R.id.explanationText)

            statusIcon.text = if (isCorrect) "✅" else "❌"
            questionText.text = "${i + 1}. ${question.text}"

            val userAnswerText = if (userAnswer != null && userAnswer >= 0) {
                question.options[userAnswer]
            } else {
                "Not answered"
            }
            yourAnswerText.text = "Your answer: $userAnswerText"
            correctAnswerText.text = "Correct answer: ${question.options[question.correctAnswer]}"
            explanationText.text = "Explanation: ${question.explanation}"

            if (!isCorrect) {
                yourAnswerText.setTextColor(resources.getColor(android.R.color.holo_red_dark))
            } else {
                yourAnswerText.setTextColor(resources.getColor(android.R.color.holo_green_dark))
            }

            container.addView(answerView)
        }

        val dialog = android.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onBackPressed() {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("Exit Test")
            .setMessage("Are you sure you want to exit? Your progress will be lost.")
            .setPositiveButton("Yes") { _, _ ->
                timer.cancel()
                super.onBackPressed()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
            .setNegativeButton("No", null)
            .show()
    }

    // ============ COMPLETE QUESTION SETS ============

    private fun getMathematicsQuestions(): List<Question> {
        return listOf(
            Question(1, "What is the square root of 144?",
                listOf("10", "11", "12", "13"), 2, "12 × 12 = 144"),
            Question(2, "Solve for x: 2x + 5 = 15",
                listOf("3", "4", "5", "6"), 2, "2x = 10, x = 5"),
            Question(3, "What is 15% of 200?",
                listOf("20", "25", "30", "35"), 2, "200 × 0.15 = 30"),
            Question(4, "If a circle has radius 5, what is its area?",
                listOf("25π", "10π", "15π", "20π"), 0, "Area = πr² = 25π"),
            Question(5, "What is the value of 2³ × 2²?",
                listOf("8", "16", "32", "64"), 2, "2⁵ = 32"),
            Question(6, "Solve: 3(x - 4) = 21",
                listOf("7", "9", "11", "13"), 2, "x - 4 = 7, x = 11"),
            Question(7, "What is the slope of y = 3x + 2?",
                listOf("2", "3", "5", "6"), 1, "Slope is coefficient of x = 3"),
            Question(8, "What is 7! (7 factorial)?",
                listOf("840", "2520", "5040", "7200"), 2, "7×6×5×4×3×2×1 = 5040"),
            Question(9, "If a triangle has angles 45°, 45°, what is the third?",
                listOf("45°", "60°", "90°", "120°"), 2, "180 - 90 = 90°"),
            Question(10, "What is √169?",
                listOf("11", "12", "13", "14"), 2, "13 × 13 = 169")
        )
    }

    private fun getScienceQuestions(): List<Question> {
        return listOf(
            Question(1, "What is the chemical symbol for Gold?",
                listOf("Go", "Gd", "Au", "Ag"), 2, "Au comes from Latin 'aurum'"),
            Question(2, "Which planet is known as the Red Planet?",
                listOf("Jupiter", "Mars", "Venus", "Saturn"), 1, "Mars has iron oxide on surface"),
            Question(3, "What is the hardest natural substance?",
                listOf("Iron", "Steel", "Diamond", "Platinum"), 2, "Diamond is the hardest"),
            Question(4, "What is the process of plants making food called?",
                listOf("Respiration", "Photosynthesis", "Transpiration", "Fermentation"), 1, "Plants use sunlight to make food"),
            Question(5, "What is H2O commonly known as?",
                listOf("Oxygen", "Hydrogen", "Water", "Salt"), 2, "H2O is water"),
            Question(6, "What is the largest organ in the human body?",
                listOf("Heart", "Liver", "Skin", "Brain"), 2, "Skin is the largest organ"),
            Question(7, "What gas do humans breathe out?",
                listOf("Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen"), 2, "We exhale CO2"),
            Question(8, "What is the speed of light?",
                listOf("300,000 km/s", "150,000 km/s", "450,000 km/s", "600,000 km/s"), 0, "Light travels at 300,000 km/s"),
            Question(9, "What is the center of an atom called?",
                listOf("Proton", "Neutron", "Electron", "Nucleus"), 3, "The nucleus contains protons and neutrons"),
            Question(10, "Which scientist developed the theory of relativity?",
                listOf("Newton", "Galileo", "Einstein", "Tesla"), 2, "Albert Einstein developed relativity")
        )
    }

    private fun getEnglishQuestions(): List<Question> {
        return listOf(
            Question(1, "Which word is a synonym for 'happy'?",
                listOf("Sad", "Joyful", "Angry", "Tired"), 1, "Joyful means happy"),
            Question(2, "What is the past tense of 'go'?",
                listOf("Goed", "Went", "Gone", "Going"), 1, "Went is past tense of go"),
            Question(3, "Which is correct?",
                listOf("There", "Their", "They're", "All of the above"), 3, "All are correct in different contexts"),
            Question(4, "What is an antonym for 'dark'?",
                listOf("Light", "Night", "Black", "Shadow"), 0, "Light is opposite of dark"),
            Question(5, "Choose the correct spelling:",
                listOf("Recieve", "Receive", "Receeve", "Recive"), 1, "Receive is correct"),
            Question(6, "What is a noun?",
                listOf("Action word", "Person, place, or thing", "Describing word", "Connecting word"), 1, "Noun names a person, place, or thing"),
            Question(7, "Which sentence is correct?",
                listOf("He don't like it", "He doesn't like it", "He not like it", "He aren't like it"), 1, "Doesn't is correct for third person"),
            Question(8, "What is the plural of 'child'?",
                listOf("Childs", "Childes", "Children", "Childern"), 2, "Children is the plural form"),
            Question(9, "What does 'synonym' mean?",
                listOf("Same meaning", "Opposite meaning", "Different meaning", "No meaning"), 0, "Synonyms have same meaning"),
            Question(10, "Which word is an adjective?",
                listOf("Run", "Beautiful", "Quickly", "And"), 1, "Beautiful describes a noun")
        )
    }

    private fun getHistoryQuestions(): List<Question> {
        return listOf(
            Question(1, "Who painted the Mona Lisa?",
                listOf("Van Gogh", "Picasso", "Da Vinci", "Rembrandt"), 2, "Leonardo da Vinci painted the Mona Lisa"),
            Question(2, "In which year did World War II end?",
                listOf("1943", "1944", "1945", "1946"), 2, "WWII ended in 1945"),
            Question(3, "Who was the first person to walk on the moon?",
                listOf("Buzz Aldrin", "Neil Armstrong", "Michael Collins", "Yuri Gagarin"), 1, "Neil Armstrong walked first"),
            Question(4, "What ancient wonder was at Alexandria?",
                listOf("Pyramid", "Colossus", "Lighthouse", "Temple"), 2, "The Lighthouse of Alexandria"),
            Question(5, "Who discovered penicillin?",
                listOf("Einstein", "Newton", "Fleming", "Curie"), 2, "Alexander Fleming discovered penicillin"),
            Question(6, "What was the name of the ship Darwin sailed on?",
                listOf("Santa Maria", "Beagle", "Endeavour", "Victory"), 1, "HMS Beagle"),
            Question(7, "Who wrote 'Romeo and Juliet'?",
                listOf("Charles Dickens", "Jane Austen", "William Shakespeare", "Mark Twain"), 2, "Shakespeare wrote it"),
            Question(8, "What ancient civilization built Machu Picchu?",
                listOf("Aztecs", "Mayans", "Incas", "Olmecs"), 2, "The Incas built Machu Picchu"),
            Question(9, "Who was the first US President?",
                listOf("John Adams", "Thomas Jefferson", "George Washington", "Benjamin Franklin"), 2, "George Washington was first"),
            Question(10, "What year did World War I begin?",
                listOf("1912", "1913", "1914", "1915"), 2, "WWI began in 1914")
        )
    }

    private fun getComputerScienceQuestions(): List<Question> {
        return listOf(
            Question(1, "What does CPU stand for?",
                listOf("Computer Processing Unit", "Central Processing Unit", "Central Program Unit", "Computer Program Unit"), 1, "CPU = Central Processing Unit"),
            Question(2, "Which language runs on Android?",
                listOf("Swift", "Kotlin", "JavaScript", "C#"), 1, "Kotlin is primary Android language"),
            Question(3, "What does RAM stand for?",
                listOf("Read Access Memory", "Random Access Memory", "Runtime Access Memory", "Rapid Access Memory"), 1, "RAM = Random Access Memory"),
            Question(4, "What is Android's IDE called?",
                listOf("Xcode", "Visual Studio", "Android Studio", "Eclipse"), 2, "Android Studio is the official IDE"),
            Question(5, "What does 'OOP' stand for?",
                listOf("Object Oriented Programming", "Open Operating Protocol", "Object Operating Protocol", "Open Oriented Programming"), 0, "OOP = Object Oriented Programming"),
            Question(6, "Which company developed Android?",
                listOf("Apple", "Microsoft", "Google", "Samsung"), 2, "Google developed Android"),
            Question(7, "What is the latest version of Android?",
                listOf("Android 13", "Android 14", "Android 15", "Android 16"), 1, "Android 14 is current"),
            Question(8, "What does 'API' stand for?",
                listOf("Application Program Interface", "Application Programming Interface", "Application Protocol Interface", "Advanced Programming Interface"), 1, "API = Application Programming Interface"),
            Question(9, "What is the default database for Android?",
                listOf("MySQL", "SQLite", "Firebase", "MongoDB"), 1, "SQLite is the default database"),
            Question(10, "What language is used for iOS apps?",
                listOf("Kotlin", "Java", "Swift", "Python"), 2, "Swift is primary iOS language")
        )
    }
}