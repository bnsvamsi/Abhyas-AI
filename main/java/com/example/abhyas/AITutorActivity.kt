package com.example.abhyas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val BackgroundColor = Color(0xFF11152F)
private val PurpleColor = Color(0xFF8064F5)
private val ChatCardColor = Color(0xFF292F5C)

class AITutorActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AITutorScreen()
            }
        }
    }
}

// MESSAGE MODEL

data class TutorMessage(
    val message: String,
    val isUser: Boolean
)

// AI TUTOR SCREEN

@Composable
fun AITutorScreen() {

    val subjects = listOf(
        "Mathematics",
        "Science",
        "Physics",
        "Chemistry",
        "Biology",
        "Computer Science",
        "Python",
        "Java",
        "Kotlin",
        "C Programming",
        "C++",
        "English"
    )

    var selectedSubject by remember {
        mutableStateOf("Mathematics")
    }

    var topic by remember {
        mutableStateOf("")
    }

    var question by remember {
        mutableStateOf("")
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var loading by remember {
        mutableStateOf(false)
    }

    val messages = remember {
        mutableStateListOf(
            TutorMessage(
                "Hello! 👋 Welcome to ABHYAS AI Tutor.\n\n" +
                        "I am your personal learning assistant. " +
                        "Select a subject, enter a topic and ask your doubt. " +
                        "I will explain it step by step!",
                false
            )
        )
    }

    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val background = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF11152F),
            Color(0xFF25205A),
            Color(0xFF11152F)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .padding(16.dp)
    ) {

        // HEADER

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "🤖",
                fontSize = 38.sp
            )

            Spacer(Modifier.width(12.dp))

            Column {

                Text(
                    text = "ABHYAS AI Tutor",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Your Personal Learning Assistant",
                    color = Color(0xFFBDB8FF),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // SUBJECT DROPDOWN

        Text(
            text = "Select Subject",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(7.dp))

        Box {

            OutlinedButton(
                onClick = {
                    expanded = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                )
            ) {

                Text(
                    text = selectedSubject,
                    modifier = Modifier.weight(1f)
                )

                Text("▼")
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                subjects.forEach { subject ->

                    DropdownMenuItem(
                        text = {
                            Text(subject)
                        },
                        onClick = {
                            selectedSubject = subject
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // TOPIC INPUT

        OutlinedTextField(
            value = topic,
            onValueChange = {
                topic = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Enter Topic")
            },
            placeholder = {
                Text("Example: Photosynthesis")
            },
            singleLine = true,
            colors = tutorFieldColors()
        )

        Spacer(Modifier.height(15.dp))

        Text(
            text = "Ask Your Doubts",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        // CHAT MESSAGES

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(messages) { message ->

                TutorChatBubble(message)
            }

            if (loading) {

                item {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = PurpleColor,
                            strokeWidth = 2.dp
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            text = "AI Tutor is thinking...",
                            color = Color(0xFFBDB8FF),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // AUTO SCROLL

        LaunchedEffect(messages.size, loading) {
            val lastIndex = messages.size +
                    if (loading) 1 else 0

            if (lastIndex > 0) {
                listState.animateScrollToItem(lastIndex - 1)
            }
        }

        Spacer(Modifier.height(10.dp))

        // QUESTION INPUT

        OutlinedTextField(
            value = question,
            onValueChange = {
                question = it
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Type your question here...")
            },
            maxLines = 3,
            colors = tutorFieldColors()
        )

        Spacer(Modifier.height(10.dp))

        // SEND BUTTON

        Button(
            onClick = {

                val enteredQuestion = question.trim()
                val enteredTopic = topic.trim()

                if (
                    enteredQuestion.isNotEmpty() &&
                    enteredTopic.isNotEmpty() &&
                    !loading
                ) {

                    messages.add(
                        TutorMessage(
                            enteredQuestion,
                            true
                        )
                    )

                    question = ""
                    loading = true

                    scope.launch {

                        val answer = withContext(
                            Dispatchers.IO
                        ) {

                            requestTutorAnswer(
                                subject = selectedSubject,
                                topic = enteredTopic,
                                question = enteredQuestion
                            )
                        }

                        messages.add(
                            TutorMessage(
                                answer,
                                false
                            )
                        )

                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PurpleColor
            )
        ) {

            Text(
                text = if (loading) {
                    "Please wait..."
                } else {
                    "Ask AI Tutor  ➤"
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// CHAT BUBBLE

@Composable
fun TutorChatBubble(message: TutorMessage) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {

        Card(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isUser) {
                    Color(0xFF6650D9)
                } else {
                    ChatCardColor
                }
            )
        ) {

            Column(
                modifier = Modifier.padding(14.dp)
            ) {

                Text(
                    text = if (message.isUser) {
                        "You"
                    } else {
                        "🤖 ABHYAS AI"
                    },
                    color = Color(0xFFD4C9FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = message.message,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }
        }
    }
}

// TEXT FIELD COLORS

@Composable
fun tutorFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color(0xFF9B83FF),
        unfocusedBorderColor = Color(0xFF77759E),
        focusedLabelColor = Color(0xFFBBAAFF),
        unfocusedLabelColor = Color(0xFFBFC5F5),
        cursorColor = Color.White,
        focusedPlaceholderColor = Color(0xFFBFC5F5),
        unfocusedPlaceholderColor = Color(0xFFBFC5F5)
    )

// FLASK BACKEND CONNECTION

fun requestTutorAnswer(
    subject: String,
    topic: String,
    question: String
): String {

    var connection: HttpURLConnection? = null

    return try {

        // Android Emulator localhost address

        val url = URL(
            "http://192.168.34.214:5000/ai-tutor"
        )

        connection =
            url.openConnection() as HttpURLConnection

        connection.requestMethod = "POST"
        connection.connectTimeout = 15000
        connection.readTimeout = 60000
        connection.doOutput = true

        connection.setRequestProperty(
            "Content-Type",
            "application/json"
        )

        val requestData = JSONObject().apply {

            put("subject", subject)
            put("topic", topic)
            put("question", question)
        }

        connection.outputStream.use { output ->

            output.write(
                requestData.toString()
                    .toByteArray(Charsets.UTF_8)
            )
        }

        val responseCode = connection.responseCode

        val responseStream = if (
            responseCode in 200..299
        ) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val responseText = responseStream
            ?.bufferedReader()
            ?.use {
                it.readText()
            } ?: ""

        val responseJson = JSONObject(responseText)

        if (responseCode in 200..299) {

            responseJson.optString(
                "answer",
                "AI could not generate an answer."
            )

        } else {

            responseJson.optString(
                "error",
                "Server error: $responseCode"
            )
        }

    } catch (e: Exception) {

        "Unable to connect to ABHYAS AI Tutor.\n\n" +
                "Please check your Flask server and network connection.\n\n" +
                "Error: ${e.message}"

    } finally {

        connection?.disconnect()
    }
}