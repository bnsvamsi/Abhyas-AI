package com.example.abhyas

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class ConceptUnderstandingActivity : ComponentActivity() {

    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }

        setContent {
            MaterialTheme {
                ConceptUnderstandingScreen(
                    speak = { message ->
                        tts?.speak(
                            message,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "ABHYAS_CONCEPT"
                        )
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun ConceptUnderstandingScreen(
    speak: (String) -> Unit
) {

    val context = LocalContext.current

    val subjects = QuestionBank.subjects

    var selectedSubject by remember {
        mutableStateOf(subjects.firstOrNull() ?: "")
    }

    val topics = remember(selectedSubject) {
        QuestionBank.getTopics(selectedSubject)
            .filter { it != "All Topics" }
    }

    var selectedTopic by remember(selectedSubject) {
        mutableStateOf(topics.firstOrNull() ?: "")
    }

    var subjectExpanded by remember {
        mutableStateOf(false)
    }

    var topicExpanded by remember {
        mutableStateOf(false)
    }

    var studentAnswer by remember {
        mutableStateOf("")
    }

    var analyzed by remember {
        mutableStateOf(false)
    }

    var voiceEnabled by remember {
        mutableStateOf(true)
    }

    var matchedKeywords by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var missingKeywords by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var understandingScore by remember {
        mutableIntStateOf(0)
    }

    var feedback by remember {
        mutableStateOf("")
    }

    var analysisMessage by remember {
        mutableStateOf("")
    }

    // Get questions only from the selected QuestionBank topic.
    val topicQuestions = remember(selectedSubject, selectedTopic) {
        (0..2).flatMap { level ->
            QuestionBank.getQuestionsByDifficulty(
                selectedSubject,
                selectedTopic,
                level
            )
        }
    }

    val currentQuestion = topicQuestions.firstOrNull()

    // Collect expected keywords from the selected topic.
    val expectedKeywords = remember(topicQuestions) {
        topicQuestions
            .flatMap { it.keywords }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase(Locale.ROOT) }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK) {

            val spokenText = result.data
                ?.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                )
                ?.firstOrNull()

            if (!spokenText.isNullOrBlank()) {
                studentAnswer = spokenText
                analyzed = false
            }
        }
    }

    fun startVoiceInput() {

        val intent = Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        ).apply {

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "en-IN"
            )

            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Explain the concept"
            )
        }

        try {
            speechLauncher.launch(intent)
        } catch (exception: Exception) {
            analysisMessage =
                "Voice recognition is not available on this device."
        }
    }

    fun analyzeUnderstanding() {

        if (studentAnswer.isBlank()) {
            analysisMessage =
                "Please explain the concept before analyzing."
            return
        }

        if (expectedKeywords.isEmpty()) {
            analysisMessage =
                "No concept keywords are available for this topic."
            return
        }

        val answer = studentAnswer.lowercase(Locale.ROOT)

        matchedKeywords = expectedKeywords.filter { keyword ->
            answer.contains(keyword.lowercase(Locale.ROOT))
        }

        missingKeywords = expectedKeywords.filter { keyword ->
            !answer.contains(keyword.lowercase(Locale.ROOT))
        }

        understandingScore =
            (matchedKeywords.size * 100) / expectedKeywords.size

        feedback = when {
            understandingScore >= 80 ->
                "Good work! You included most of the important concepts."

            understandingScore >= 50 ->
                "You have understood some important points. Review the missing concepts."

            else ->
                "Let's learn this topic step by step. Review the important concepts and try again."
        }

        analysisMessage = ""

        analyzed = true

        if (voiceEnabled) {
            speak(feedback)
        }
    }

    val background = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF10142B),
            Color(0xFF242052),
            Color(0xFF171A36)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = {
                    (context as? Activity)?.finish()
                }
            ) {
                Text("← Back", color = Color.White)
            }

            Spacer(Modifier.weight(1f))

            Text(
                "CONCEPT LEARNING",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.weight(1f))

            TextButton(
                onClick = {
                    voiceEnabled = !voiceEnabled
                    if (voiceEnabled) {
                        speak("Voice assistant enabled")
                    }
                }
            ) {
                Text(
                    if (voiceEnabled) "🔊" else "🔇",
                    fontSize = 20.sp
                )
            }
        }

        Spacer(Modifier.height(15.dp))

        // MASCOT CARD

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF303565)
            )
        ) {

            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text("🤖", fontSize = 45.sp)

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "ABHYAS AI Tutor",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Text(
                        "Explain what you have learned!",
                        color = Color.LightGray
                    )
                }

                TextButton(
                    onClick = {
                        speak(
                            "Welcome to Concept Understanding. " +
                                    "Select a topic and explain what you learned."
                        )
                    }
                ) {
                    Text("Speak", color = Color.Cyan)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // SUBJECT SELECTION

        Text(
            "Select Subject",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Box(Modifier.fillMaxWidth()) {

            OutlinedButton(
                onClick = {
                    subjectExpanded = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(selectedSubject, color = Color.White)
            }

            DropdownMenu(
                expanded = subjectExpanded,
                onDismissRequest = {
                    subjectExpanded = false
                }
            ) {

                subjects.forEach { subject ->

                    DropdownMenuItem(
                        text = { Text(subject) },
                        onClick = {
                            selectedSubject = subject
                            selectedTopic = QuestionBank
                                .getTopics(subject)
                                .firstOrNull { it != "All Topics" }
                                ?: ""

                            studentAnswer = ""
                            analyzed = false
                            subjectExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // TOPIC SELECTION

        Text(
            "Select Topic",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Box(Modifier.fillMaxWidth()) {

            OutlinedButton(
                onClick = {
                    topicExpanded = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    selectedTopic.ifBlank { "Select Topic" },
                    color = Color.White
                )
            }

            DropdownMenu(
                expanded = topicExpanded,
                onDismissRequest = {
                    topicExpanded = false
                }
            ) {

                topics.forEach { topic ->

                    DropdownMenuItem(
                        text = { Text(topic) },
                        onClick = {
                            selectedTopic = topic
                            studentAnswer = ""
                            analyzed = false
                            topicExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // QUESTION CARD

        Text(
            "Your Concept Question",
            color = Color.Cyan,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )

        Spacer(Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF303565)
            ),
            shape = RoundedCornerShape(18.dp)
        ) {

            Column(Modifier.padding(18.dp)) {

                if (currentQuestion != null) {

                    Text(
                        currentQuestion.question,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(
                        onClick = {
                            speak(currentQuestion.question)
                        }
                    ) {
                        Text("🔊 Read Question", color = Color.Cyan)
                    }

                } else {

                    Text(
                        "No questions available for this topic.",
                        color = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // STUDENT EXPLANATION

        Text(
            "Explain the Concept in Your Own Words",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = studentAnswer,
            onValueChange = {
                studentAnswer = it
                analyzed = false
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            placeholder = {
                Text("Write your explanation here...")
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.Cyan,
                unfocusedBorderColor = Color.LightGray
            )
        )

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                startVoiceInput()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🎤 Explain Using Voice")
        }

        Spacer(Modifier.height(15.dp))

        Button(
            onClick = {
                analyzeUnderstanding()
            },
            enabled = currentQuestion != null &&
                    expectedKeywords.isNotEmpty() &&
                    studentAnswer.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Analyze My Understanding")
        }

        if (analysisMessage.isNotBlank()) {

            Spacer(Modifier.height(12.dp))

            Text(
                analysisMessage,
                color = Color(0xFFFFD180)
            )
        }

        // ANALYSIS RESULTS

        if (analyzed) {

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF303565)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {

                Column(Modifier.padding(18.dp)) {

                    Text(
                        "Understanding Analysis",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(15.dp))

                    Text(
                        "$understandingScore% keyword coverage",
                        color = Color.Cyan,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = {
                            understandingScore / 100f
                        },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.Cyan,
                        trackColor = Color.DarkGray
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        "Feedback",
                        color = Color.Cyan,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        feedback,
                        color = Color.White
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        "Concepts Identified",
                        color = Color(0xFF81E6B2),
                        fontWeight = FontWeight.Bold
                    )

                    if (matchedKeywords.isEmpty()) {
                        Text(
                            "No configured keywords matched.",
                            color = Color.White
                        )
                    } else {
                        matchedKeywords.forEach {
                            Text(
                                "✓ $it",
                                color = Color.White
                            )
                        }
                    }

                    Spacer(Modifier.height(15.dp))

                    Text(
                        "Concepts to Review",
                        color = Color(0xFFFFD180),
                        fontWeight = FontWeight.Bold
                    )

                    if (missingKeywords.isEmpty()) {
                        Text(
                            "All configured keywords were identified!",
                            color = Color.White
                        )
                    } else {
                        missingKeywords.forEach {
                            Text(
                                "• $it",
                                color = Color.White
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = {
                            studentAnswer = ""
                            analyzed = false
                            matchedKeywords = emptyList()
                            missingKeywords = emptyList()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Try Again")
                    }

                    OutlinedButton(
                        onClick = {
                            speak(
                                feedback +
                                        " Review these concepts: " +
                                        missingKeywords.joinToString(", ")
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🔊 Listen to Feedback")
                    }
                }
            }
        }

        Spacer(Modifier.height(25.dp))
    }
}