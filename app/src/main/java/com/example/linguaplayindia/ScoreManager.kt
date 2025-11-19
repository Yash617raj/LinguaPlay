package com.example.linguaplayindia

import android.content.Context

object ScoreManager {
    private const val PREFS = "ScorePrefs"
    private const val KEY_CORRECT = "correct"
    private const val KEY_WRONG = "wrong"

    fun addScore(context: Context, correct: Boolean) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val editor = prefs.edit()

        val correctCount = prefs.getInt(KEY_CORRECT, 0)
        val wrongCount = prefs.getInt(KEY_WRONG, 0)

        if (correct) {
            editor.putInt(KEY_CORRECT, correctCount + 1)
        } else {
            editor.putInt(KEY_WRONG, wrongCount + 1)
        }
        editor.apply()
    }

    fun getCorrect(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_CORRECT, 0)
    }

    fun getWrong(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_WRONG, 0)
    }

    fun reset(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_CORRECT, 0)
            .putInt(KEY_WRONG, 0)
            .apply()
    }
}
