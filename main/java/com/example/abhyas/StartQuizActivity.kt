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
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class StartQuizActivity : ComponentActivity() {

    private var textToSpeech: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
            }
        }

        setContent {
            MaterialTheme {
                StartQuizScreen(
                    speak = { message ->
                        textToSpeech?.speak(
                            message,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "ABHYAS_TTS"
                        )
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun StartQuizScreen(speak: (String) -> Unit) {

    val context = LocalContext.current

    var selectedSubject by remember {
        mutableStateOf(QuestionBank.subjects.firstOrNull() ?: "")
    }

    var selectedTopic by remember {
        mutableStateOf("All Topics")
    }

    var difficulty by remember {
        mutableIntStateOf(0)
    }

    var questionList by remember {
        mutableStateOf(emptyList<QuizQuestion>())
    }

    var currentQuestion by remember {
        mutableStateOf<QuizQuestion?>(null)
    }

    var questionIndex by remember {
        mutableIntStateOf(0)
    }

    var selectedAnswer by remember {
        mutableIntStateOf(-1)
    }

    var studentExplanation by remember {
        mutableStateOf("")
    }

    var feedback by remember {
        mutableStateOf("")
    }

    var score by remember {
        mutableIntStateOf(0)
    }

    var attempts by remember {
        mutableIntStateOf(0)
    }

    var answerSubmitted by remember {
        mutableStateOf(false)
    }

    var quizFinished by remember {
        mutableStateOf(false)
    }

    var voiceEnabled by remember {
        mutableStateOf(true)
    }

    var subjectMenuExpanded by remember {
        mutableStateOf(false)
    }

    var topicMenuExpanded by remember {
        mutableStateOf(false)
    }

    // ROBOT EXPRESSIONS

    var robotExpression by remember {
        mutableStateOf("normal")
    }

    var robotMessage by remember {
        mutableStateOf(
            "Hi! I'm your ABHYAS AI Assistant. " +
                "Choose a subject and let's learn together!"
        )
    }

    // SELECT ROBOT IMAGE

    val robotImage = when (robotExpression) {
        "happy" -> R.drawable.img_h
        "sad" -> R.drawable.img_1
        else -> R.drawable.img
    }

    val topics = remember(selectedSubject) {
        QuestionBank.getTopics(selectedSubject)
            .filter { it != "All Topics" }
    }

    fun loadQuestions(resetScore: Boolean = true) {

        questionList = QuestionBank.getQuestionsByDifficulty(
            selectedSubject,
            selectedTopic,
            difficulty
        )

        questionIndex = 0
        currentQuestion = questionList.firstOrNull()

        selectedAnswer = -1
        studentExplanation = ""
        feedback = ""
        answerSubmitted = false
        quizFinished = false

        robotExpression = "normal"
        robotMessage =
            "Let's learn step by step. Read the question carefully!"

        if (resetScore) {
            score = 0
            attempts = 0
        }

        if (currentQuestion == null) {
            feedback = "No questions available for this selection."
            robotMessage = feedback
        }
    }

    LaunchedEffect(selectedSubject, selectedTopic) {
        difficulty = 0
        loadQuestions()
    }

    // VOICE INPUT

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK) {

            val spokenText = result.data
                ?.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                )
                ?.firstOrNull()

            if (!spokenText.isNullOrBlank()) {
                studentExplanation = spokenText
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
                "Speak your explanation"
            )
        }

        try {
            speechLauncher.launch(intent)
        } catch (exception: Exception) {
            feedback =
                "Voice recognition is not available on this device."
            robotMessage = feedback
        }
    }

    // SUBMIT ANSWER

    fun submitAnswer() {

        val question = currentQuestion ?: return

        if (answerSubmitted) return

        if (selectedAnswer !in question.options.indices) return

        answerSubmitted = true
        attempts++

        val selectedOption = question.options[selectedAnswer]

        val isCorrect =
            selectedOption == question.correctAnswer

        QuizProgressStore.recordAnswer(
            context = context,
            subject = question.subject,
            topic = question.topic,
            isCorrect = isCorrect
        )

        val explanationMatches = question.keywords.any { keyword ->
            studentExplanation.contains(
                keyword,
                ignoreCase = true
            )
        }

        if (isCorrect) {

            score++

            // HAPPY ROBOT
            robotExpression = "happy"

            if (explanationMatches) {

                feedback =
                    "Excellent! Correct answer and good explanation."

                if (difficulty < 2) {

                    difficulty++

                    feedback +=
                        "\nNext question will be harder."

                    if (voiceEnabled) {
                        speak(
                            "Excellent! Your answer is correct. " +
                                "Let's move to the next difficulty level."
                        )
                    }

                } else {

                    if (voiceEnabled) {
                        speak(
                            "Excellent! You completed the hard level."
                        )
                    }
                }

            } else {

                feedback =
                    "Your answer is correct! Now improve your explanation.\n\n" +
                        "Try including these concepts: " +
                        question.keywords.joinToString(", ")

                if (voiceEnabled) {
                    speak(
                        "Your answer is correct. " +
                            "Please explain the concept more clearly."
                    )
                }
            }

        } else {

            // SAD ROBOT
            robotExpression = "sad"

            feedback =
                "Let's learn from this question.\n\n" +
                    "Correct answer: ${question.correctAnswer}\n\n" +
                    question.explanation

            if (voiceEnabled) {
                speak(
                    "Let's understand this concept. " +
                        question.explanation
                )
            }
        }

        robotMessage = feedback
    }

    // NEXT QUESTION

    fun goToNextQuestion() {

        selectedAnswer = -1
        studentExplanation = ""
        feedback = ""
        answerSubmitted = false

        robotExpression = "normal"

        robotMessage =
            "Ready for the next question? Take your time!"

        if (
            difficulty > 0 &&
            currentQuestion?.difficulty != difficulty
        ) {
            loadQuestions(resetScore = false)
            return
        }

        val nextIndex = questionIndex + 1

        if (nextIndex < questionList.size) {

            questionIndex = nextIndex
            currentQuestion = questionList[nextIndex]

            if (voiceEnabled) {
                speak(currentQuestion?.question ?: "")
            }

        } else {

            currentQuestion = null
            quizFinished = true

            robotExpression = "happy"

            robotMessage =
                "Amazing work! You completed the quiz. " +
                    "Keep learning with ABHYAS!"

            if (voiceEnabled) {
                speak("Quiz completed. Great work!")
            }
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
                "ABHYAS QUIZ",
                color = Color.White,
                fontSize = 22.sp,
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
                    fontSize = 22.sp
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // AI ROBOT CARD WITH IMAGE EXPRESSIONS

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF303565)
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // ROBOT IMAGE

                    Image(
                        painter = painterResource(id = robotImage),
                        contentDescription = "ABHYAS AI Robot",
                        modifier = Modifier.size(90.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            "ABHYAS AI Assistant",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )

                        Text(
                            when (robotExpression) {
                                "happy" -> "Great job! Keep it up!"
                                "sad" -> "Let's learn from mistakes."
                                else -> "Your learning companion"
                            },
                            color = Color.LightGray,
                            fontSize = 13.sp
                        )
                    }

                    TextButton(
                        onClick = {
                            speak(robotMessage)
                        }
                    ) {
                        Text("🔊 Speak", color = Color.Cyan)
                    }
                }

                Spacer(Modifier.height(14.dp))

                // ROBOT SPEECH BUBBLE

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = 4.dp,
                        bottomEnd = 18.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE3F8FF)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {

                        Text(
                            "☁️ Robot says",
                            color = Color(0xFF175078),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            robotMessage,
                            color = Color(0xFF172B4D),
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // SUBJECT DROPDOWN

        Text(
            "Select Subject",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Box(modifier = Modifier.fillMaxWidth()) {

            OutlinedButton(
                onClick = {
                    subjectMenuExpanded = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(selectedSubject, color = Color.White)
            }

            DropdownMenu(
                expanded = subjectMenuExpanded,
                onDismissRequest = {
                    subjectMenuExpanded = false
                }
            ) {

                QuestionBank.subjects.forEach { subject ->

                    DropdownMenuItem(
                        text = { Text(subject) },
                        onClick = {
                            selectedSubject = subject
                            selectedTopic = "All Topics"
                            subjectMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // TOPIC DROPDOWN

        Text(
            "Select Topic",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Box(modifier = Modifier.fillMaxWidth()) {

            OutlinedButton(
                onClick = {
                    topicMenuExpanded = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(selectedTopic, color = Color.White)
            }

            DropdownMenu(
                expanded = topicMenuExpanded,
                onDismissRequest = {
                    topicMenuExpanded = false
                }
            ) {

                DropdownMenuItem(
                    text = { Text("All Topics") },
                    onClick = {
                        selectedTopic = "All Topics"
                        topicMenuExpanded = false
                    }
                )

                topics.forEach { topic ->

                    DropdownMenuItem(
                        text = { Text(topic) },
                        onClick = {
                            selectedTopic = topic
                            topicMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // QUIZ INFORMATION

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            QuizInfoCard(
                "Difficulty",
                when (difficulty) {
                    0 -> "Easy"
                    1 -> "Medium"
                    else -> "Hard"
                }
            )

            QuizInfoCard("Score", score.toString())

            QuizInfoCard("Attempts", attempts.toString())
        }

        Spacer(Modifier.height(20.dp))

        // QUIZ COMPLETED

        if (quizFinished) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF303565)
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "🎉 Quiz Completed!",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Score: $score",
                        color = Color(0xFF72F1FF),
                        fontSize = 20.sp
                    )

                    Text(
                        "Total attempts: $attempts",
                        color = Color.White
                    )

                    Spacer(Modifier.height(15.dp))

                    Button(
                        onClick = {
                            difficulty = 0
                            loadQuestions()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3978FF)
                        )
                    ) {
                        Text("Restart Quiz", color = Color.White)
                    }

                    OutlinedButton(
                        onClick = {
                            context.startActivity(
                                Intent(
                                    context,
                                    ProgressActivity::class.java
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Progress", color = Color.White)
                    }
                }
            }

        } else {

            val question = currentQuestion

            if (question != null) {

                Text(
                    "Question ${questionIndex + 1} / ${questionList.size}",
                    color = Color(0xFF72F1FF),
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                // QUESTION CARD

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF303565)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            question.topic,
                            color = Color(0xFF72F1FF),
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            question.question,
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(
                            onClick = {
                                speak(question.question)
                            }
                        ) {
                            Text(
                                "🔊 Read Question",
                                color = Color(0xFF72F1FF)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // OPTIONS

                question.options.forEachIndexed { index, option ->

                    val isSelected = selectedAnswer == index

                    val isCorrectOption =
                        answerSubmitted &&
                            option == question.correctAnswer

                    val isWrongSelected =
                        answerSubmitted &&
                            isSelected &&
                            !isCorrectOption

                    val cardColor = when {
                        isCorrectOption -> Color(0xFF176B48)
                        isWrongSelected -> Color(0xFF9B3038)
                        isSelected -> Color(0xFF2459A8)
                        else -> Color(0xFF202B49)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = cardColor
                        ),
                        onClick = {
                            if (!answerSubmitted) {
                                selectedAnswer = index
                            }
                        }
                    ) {

                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    if (!answerSubmitted) {
                                        selectedAnswer = index
                                    }
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = Color.White,
                                    unselectedColor = Color.LightGray
                                )
                            )

                            Text(
                                option,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                },
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(15.dp))

                // STUDENT EXPLANATION

                Text(
                    "Explain your understanding",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = studentExplanation,
                    onValueChange = {
                        studentExplanation = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !answerSubmitted,
                    minLines = 3,
                    placeholder = {
                        Text(
                            "Explain the concept in your own words",
                            color = Color.LightGray
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        disabledTextColor = Color(0xFFB8F4FF),
                        focusedBorderColor = Color(0xFF72F1FF),
                        unfocusedBorderColor = Color(0xFF8B91B5),
                        disabledBorderColor = Color(0xFF8B91B5),
                        cursorColor = Color(0xFF72F1FF),
                        focusedLabelColor = Color(0xFF72F1FF),
                        unfocusedLabelColor = Color.LightGray
                    )
                )

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        startVoiceInput()
                    },
                    enabled = !answerSubmitted,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "🎤 Speak Your Explanation",
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(14.dp))

                // SUBMIT ANSWER

                Button(
                    onClick = {
                        submitAnswer()
                    },
                    enabled = selectedAnswer >= 0 && !answerSubmitted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3978FF),
                        disabledContainerColor = Color(0xFF454B65)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Submit Answer",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // FEEDBACK AND NEXT BUTTON

                if (feedback.isNotBlank()) {

                    Spacer(Modifier.height(14.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF202B49)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                feedback,
                                color = Color(0xFFB8F4FF),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 23.sp
                            )

                            Spacer(Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    goToNextQuestion()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF3978FF)
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {

                                Text(
                                    if (
                                        questionIndex == questionList.lastIndex &&
                                        !(difficulty > 0 &&
                                            currentQuestion?.difficulty != difficulty)
                                    ) {
                                        "Submit Quiz"
                                    } else {
                                        "Next Question  →"
                                    },
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

            } else {

                Text(
                    feedback.ifBlank {
                        "No questions available for this selection."
                    },
                    color = Color(0xFFB8F4FF)
                )
            }
        }
    }
}

@Composable
fun QuizInfoCard(
    title: String,
    value: String
) {

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF303565)
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                title,
                color = Color.LightGray,
                fontSize = 12.sp
            )

            Text(
                value,
                color = Color(0xFF72F1FF),
                fontWeight = FontWeight.Bold
            )
        }
    }
}