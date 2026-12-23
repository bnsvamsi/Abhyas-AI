package com.example.abhyas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class ProgressActivity : ComponentActivity() {

    private var refreshKey by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                ProgressScreen(
                    context = this,
                    refreshKey = refreshKey
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshKey++
    }
}

@Composable
fun ProgressScreen(
    context: android.content.Context,
    refreshKey: Int
) {
    val savedProgress = remember(refreshKey) {
        QuizProgressStore.getAllProgress(context)
    }

    // Build the topic list only from QuestionBank.
    val allTopics = remember {
        QuestionBank.subjects.flatMap { subject ->
            QuestionBank.getTopics(subject).map { topic ->
                subject to topic
            }
        }
    }

    val progressMap = savedProgress.associateBy {
        it.subject to it.topic
    }

    val topicRows = allTopics.map { key ->
        progressMap[key] ?: TopicProgress(
            subject = key.first,
            topic = key.second,
            attempts = 0,
            correctAnswers = 0
        )
    }

    val strongTopics = topicRows.filter { it.status == "Strong" }
    val weakTopics = topicRows.filter { it.status == "Weak" }
    val improvingTopics = topicRows.filter { it.status == "Improving" }
    val notAttempted = topicRows.filter { it.attempts == 0 }
    val needsMoreData = topicRows.filter {
        it.attempts in 1..4
    }

    val totalAttempts = savedProgress.sumOf { it.attempts }
    val totalCorrect = savedProgress.sumOf { it.correctAnswers }
    val overallAccuracy = if (totalAttempts > 0) {
        totalCorrect * 100 / totalAttempts
    } else {
        0
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF100D25)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "My Learning Progress",
                    fontSize = 25.sp,
                    color = Color.White
                )
                Text(
                    text = "Your QuestionBank topic performance",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryCard(
                        title = "Attempts",
                        value = totalAttempts.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Correct",
                        value = totalCorrect.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Accuracy",
                        value = "$overallAccuracy%",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    "Strong Areas",
                    color = Color(0xFF70E6A0),
                    fontSize = 20.sp
                )
            }

            if (strongTopics.isEmpty()) {
                item {
                    EmptyMessage("No strong topics yet. Keep practising!")
                }
            } else {
                items(strongTopics) { topic ->
                    TopicCard(topic)
                }
            }

            item {
                Text(
                    "Weak Areas",
                    color = Color(0xFFFF8585),
                    fontSize = 20.sp
                )
            }

            if (weakTopics.isEmpty()) {
                item {
                    EmptyMessage("No weak topics identified yet.")
                }
            } else {
                items(weakTopics) { topic ->
                    TopicCard(topic)
                }
            }

            item {
                Text(
                    "Improving Areas",
                    color = Color(0xFFFFD166),
                    fontSize = 20.sp
                )
            }

            if (improvingTopics.isEmpty()) {
                item {
                    EmptyMessage("No improving topics yet.")
                }
            } else {
                items(improvingTopics) { topic ->
                    TopicCard(topic)
                }
            }

            item {
                Text(
                    "Not Enough Data",
                    color = Color(0xFFB9B5D1),
                    fontSize = 20.sp
                )
            }

            if (needsMoreData.isEmpty()) {
                item {
                    EmptyMessage("No topics waiting for more attempts.")
                }
            } else {
                items(needsMoreData) { topic ->
                    TopicCard(topic)
                }
            }

            item {
                Text(
                    "Not Attempted",
                    color = Color.LightGray,
                    fontSize = 20.sp
                )
            }

            if (notAttempted.isEmpty()) {
                item {
                    EmptyMessage("You have attempted all listed topics.")
                }
            } else {
                items(notAttempted) { topic ->
                    TopicCard(topic)
                }
            }

            item {
                Text(
                    "Classification: minimum 5 attempts per topic. " +
                            "Strong: 80%+, Improving: 50–79%, Weak: below 50%.",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF292344)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(title, color = Color.LightGray, fontSize = 12.sp)
            Text(value, color = Color.White, fontSize = 21.sp)
        }
    }
}

@Composable
fun TopicCard(topic: TopicProgress) {
    val statusColor = when (topic.status) {
        "Strong" -> Color(0xFF70E6A0)
        "Weak" -> Color(0xFFFF8585)
        "Improving" -> Color(0xFFFFD166)
        else -> Color.LightGray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF292344)
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                topic.topic,
                color = Color.White,
                fontSize = 17.sp
            )

            Text(
                topic.subject,
                color = Color.LightGray,
                fontSize = 13.sp
            )

            Text(
                "Attempts: ${topic.attempts}   " +
                        "Correct: ${topic.correctAnswers}   " +
                        "Accuracy: ${topic.accuracy}%",
                color = Color.White,
                fontSize = 13.sp
            )

            Text(
                topic.status,
                color = statusColor,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun EmptyMessage(message: String) {
    Text(
        text = message,
        color = Color.LightGray,
        fontSize = 14.sp,
        modifier = Modifier.padding(vertical = 5.dp)
    )
}