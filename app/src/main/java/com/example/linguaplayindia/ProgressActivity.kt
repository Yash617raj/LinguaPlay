package com.example.linguaplayindia

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProgressActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progress)

        val tvCorrect = findViewById<TextView>(R.id.tvCorrect)
        val tvWrong = findViewById<TextView>(R.id.tvWrong)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)
        val btnReset = findViewById<Button>(R.id.btnReset)

        // Initial load
        updateUI(tvCorrect, tvWrong, tvTotal)

        // Reset button
        btnReset.setOnClickListener {
            ScoreManager.reset(this)
            updateUI(tvCorrect, tvWrong, tvTotal)
        }
    }

    private fun updateUI(tvCorrect: TextView, tvWrong: TextView, tvTotal: TextView) {
        val correct = ScoreManager.getCorrect(this)
        val wrong = ScoreManager.getWrong(this)
        val total = correct + wrong

        tvCorrect.text = "✅ Correct Answers: $correct"
        tvWrong.text = "❌ Wrong Answers: $wrong"
        tvTotal.text = "📊 Total Attempts: $total"
    }
}
