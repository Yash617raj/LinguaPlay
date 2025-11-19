package com.example.linguaplayindia

import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan


class GameErrorSpotterActivity : AppCompatActivity() {

    private lateinit var tvSentence: TextView
    private lateinit var tvFeedback: TextView
    private lateinit var btnNext: Button

    private lateinit var questions: List<Map<String, Any>>
    private var currentIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_error_spotter)

        tvSentence = findViewById(R.id.tvSentence)
        tvFeedback = findViewById(R.id.tvFeedback)
        btnNext = findViewById(R.id.btnNext)

        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val lang = prefs.getString("selected_language", "English") ?: "English"

        // Load questions
        questions = QuestionManager.loadQuestions(this, lang, "error_spotter")

        loadQuestion()

        btnNext.setOnClickListener {
            currentIndex++
            if (currentIndex < questions.size) {
                loadQuestion()
            } else {
                tvFeedback.text = getString(R.string.completed)
                tvFeedback.setTextColor(Color.YELLOW)
                btnNext.visibility = View.GONE
            }
        }
    }

    private fun loadQuestion() {
        tvFeedback.visibility = View.GONE
        btnNext.visibility = View.GONE

        val q = questions[currentIndex]
        val sentence = q["sentence"].toString()
        val wrongWord = q["wrong"].toString().trim()
        val correctWord = q["correct"].toString().trim()

        val words = sentence.split(" ")
        val spannable = SpannableString(sentence)

        var start = 0
        words.forEach { word ->

            val end = start + word.length

            val clickable = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    tvFeedback.visibility = View.VISIBLE

                    val cleanedWord = word.replace("[.,!?]".toRegex(), "")

                    if (cleanedWord.equals(wrongWord, ignoreCase = true)) {
                        tvFeedback.text = "✅ Wrong word spotted!\nCorrect: $correctWord"
                        tvFeedback.setTextColor(Color.GREEN)
                        ScoreManager.addScore(this@GameErrorSpotterActivity, true)
                    } else {
                        tvFeedback.text = "⚠️ That's not the incorrect word."
                        tvFeedback.setTextColor(Color.YELLOW)
                        ScoreManager.addScore(this@GameErrorSpotterActivity, false)
                    }

                    animateFeedback(tvFeedback)
                    btnNext.visibility = View.VISIBLE

                    tvSentence.movementMethod = null
                    tvSentence.text = tvSentence.text
                }
            }

            spannable.setSpan(clickable, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            start = end + 1
        }

        tvSentence.text = spannable
        tvSentence.movementMethod = LinkMovementMethod.getInstance()
    }


    private fun animateFeedback(view: TextView) {
        ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.1f, 1f).setDuration(400).start()
        ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.1f, 1f).setDuration(400).start()
    }
}
