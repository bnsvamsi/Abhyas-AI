package com.example.abhyas

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class TopicProgress(
    val subject: String,
    val topic: String,
    val attempts: Int,
    val correctAnswers: Int
) {
    val accuracy: Int
        get() = if (attempts == 0) 0
        else (correctAnswers * 100) / attempts

    val status: String
        get() = when {
            attempts < 5 -> "Not Enough Data"
            accuracy >= 80 -> "Strong"
            accuracy >= 50 -> "Improving"
            else -> "Weak"
        }
}

object QuizProgressStore {

    private const val PREFS = "abhyas_quiz_progress"
    private const val KEY_PROGRESS = "topic_progress"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    fun recordAnswer(
        context: Context,
        subject: String,
        topic: String,
        isCorrect: Boolean
    ) {
        // Only accept topics already present in QuestionBank.
        if (subject !in QuestionBank.subjects) return
        if (topic !in QuestionBank.getTopics(subject)) return

        val allStats = getAllProgress(context).toMutableList()

        val index = allStats.indexOfFirst {
            it.subject == subject && it.topic == topic
        }

        if (index >= 0) {
            val old = allStats[index]
            allStats[index] = old.copy(
                attempts = old.attempts + 1,
                correctAnswers = old.correctAnswers +
                        if (isCorrect) 1 else 0
            )
        } else {
            allStats.add(
                TopicProgress(
                    subject = subject,
                    topic = topic,
                    attempts = 1,
                    correctAnswers = if (isCorrect) 1 else 0
                )
            )
        }

        save(context, allStats)
    }

    fun getAllProgress(context: Context): List<TopicProgress> {
        val json = preferences(context).getString(KEY_PROGRESS, "[]")
            ?: "[]"

        return try {
            val array = JSONArray(json)
            val result = mutableListOf<TopicProgress>()

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                result.add(
                    TopicProgress(
                        subject = item.getString("subject"),
                        topic = item.getString("topic"),
                        attempts = item.getInt("attempts"),
                        correctAnswers = item.getInt("correct")
                    )
                )
            }

            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun save(
        context: Context,
        stats: List<TopicProgress>
    ) {
        val array = JSONArray()

        stats.forEach { item ->
            val obj = JSONObject().apply {
                put("subject", item.subject)
                put("topic", item.topic)
                put("attempts", item.attempts)
                put("correct", item.correctAnswers)
            }
            array.put(obj)
        }

        preferences(context).edit()
            .putString(KEY_PROGRESS, array.toString())
            .apply()
    }
}