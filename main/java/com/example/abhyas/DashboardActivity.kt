package com.example.abhyas

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Navy = Color(0xFF10152F)
private val Purple = Color(0xFF6554D9)
private val Blue = Color(0xFF3488E8)
private val CardColor = Color(0xFF202747)

class DashboardActivity : ComponentActivity() {

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private var speakingState by mutableStateOf(false)
    private var dashboardUsername by mutableStateOf("Student")

    // Read the currently logged-in user's details
    private fun loadUsername(): String {
        val prefs = getSharedPreferences(
            "ABHYAS_PREFS",
            MODE_PRIVATE
        )

        val savedName = prefs.getString("username", null)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        if (savedName != null) return savedName

        val studentName = prefs.getString("student_name", null)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        if (studentName != null) return studentName

        val email = prefs.getString("email", null)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        return email?.substringBefore("@")
            ?: "Student"
    }

    private fun initializeVoiceAssistant() {
        tts = TextToSpeech(this) { status ->

            ttsReady = status == TextToSpeech.SUCCESS

            if (ttsReady) {
                tts?.language = Locale("en", "IN")

                tts?.setOnUtteranceProgressListener(
                    object : UtteranceProgressListener() {

                        override fun onStart(utteranceId: String?) {
                            runOnUiThread {
                                speakingState = true
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            runOnUiThread {
                                speakingState = false
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            runOnUiThread {
                                speakingState = false
                            }
                        }
                    }
                )
            }
        }
    }

    private fun speakWelcome() {
        if (!ttsReady) return

        val message =
            "Welcome to Abhyas, $dashboardUsername. Let's learn something new today."

        tts?.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "abhyas_welcome"
        )
    }

    private fun stopVoice() {
        tts?.stop()
        speakingState = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dashboardUsername = loadUsername()

        initializeVoiceAssistant()

        setContent {
            MaterialTheme {
                DashboardScreen(
                    username = dashboardUsername,
                    isSpeaking = speakingState,

                    onStartQuiz = {
                        startActivity(
                            Intent(
                                this,
                                StartQuizActivity::class.java
                            )
                        )
                    },

                    onAiTutor = {
                        startActivity(
                            Intent(
                                this,
                                AITutorActivity::class.java
                            )
                        )
                    },

                    onProgress = {
                        startActivity(
                            Intent(
                                this,
                                ProgressActivity::class.java
                            )
                        )
                    },

                    onProfile = {
                        startActivity(
                            Intent(
                                this,
                                ProfileActivity::class.java
                            )
                        )
                    },

                    onVoice = {
                        speakWelcome()
                    },

                    onStopVoice = {
                        stopVoice()
                    }
                )
            }
        }
    }

    // Refresh username whenever user returns from Profile
    override fun onResume() {
        super.onResume()
        dashboardUsername = loadUsername()
    }

    override fun onDestroy() {
        stopVoice()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}

@Composable
fun DashboardScreen(
    username: String,
    isSpeaking: Boolean,
    onStartQuiz: () -> Unit,
    onAiTutor: () -> Unit,
    onProgress: () -> Unit,
    onProfile: () -> Unit,
    onVoice: () -> Unit,
    onStopVoice: () -> Unit
) {
    val background = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF10152F),
            Color(0xFF171D40),
            Color(0xFF25205A)
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            DashboardBottomBar(
                onHome = {},
                onQuiz = onStartQuiz,
                onProgress = onProgress,
                onProfile = onProfile
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 20.dp, bottom = 24.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ABHYAS",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "LEARN • PRACTICE • GROW",
                        color = Color(0xFFB9B8F7),
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF34345F),
                    modifier = Modifier
                        .size(46.dp)
                        .clickable { onProfile() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("👤", fontSize = 23.sp)
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            // Updated username
            Text(
                text = "Hello, $username 👋",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Ready to continue your learning journey?",
                color = Color(0xFFBEC5E8),
                fontSize = 14.sp
            )

            Spacer(Modifier.height(20.dp))

            // Robot mascot
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(25.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardColor
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedMascot()

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Hi $username! I'm your ABHYAS AI buddy.",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Let's make learning smarter and easier!",
                        color = Color(0xFFBEC5E8),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(15.dp))

                    Button(
                        onClick = {
                            if (isSpeaking) {
                                onStopVoice()
                            } else {
                                onVoice()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            if (isSpeaking) "⏹ Stop Voice"
                            else "🔊 Talk to Mascot"
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Your Learning Space",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(14.dp))

            FeatureCard(
                emoji = "📝",
                title = "Start Quiz",
                description = "Test your knowledge with subject-wise quizzes.",
                buttonText = "Start Learning",
                gradient = listOf(
                    Color(0xFF6554D9),
                    Color(0xFF3989E8)
                ),
                onClick = onStartQuiz
            )

            Spacer(Modifier.height(13.dp))

            FeatureCard(
                emoji = "🤖",
                title = "AI Tutor",
                description = "Understand concepts and clear your doubts.",
                buttonText = "Open AI Tutor",
                gradient = listOf(
                    Color(0xFF8A4DCE),
                    Color(0xFF5C55D9)
                ),
                onClick = onAiTutor
            )

            Spacer(Modifier.height(13.dp))

            FeatureCard(
                emoji = "📊",
                title = "My Progress",
                description = "Explore your strong and weak topics.",
                buttonText = "View Progress",
                gradient = listOf(
                    Color(0xFF168F9D),
                    Color(0xFF3478D8)
                ),
                onClick = onProgress
            )

            Spacer(Modifier.height(13.dp))

            FeatureCard(
                emoji = "👤",
                title = "My Profile",
                description = "View and update your student details.",
                buttonText = "Open Profile",
                gradient = listOf(
                    Color(0xFFB05A9B),
                    Color(0xFF6855C8)
                ),
                onClick = onProfile
            )

            Spacer(Modifier.height(22.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF30305D)
                )
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        text = "✨ Daily Motivation",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        text = "\"Every question you practice makes you stronger.\"",
                        color = Color(0xFFD6D7F7),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Keep learning. Keep growing. 💙",
                color = Color(0xFFB9B8F7),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun AnimatedMascot() {
    val transition = rememberInfiniteTransition(
        label = "mascot"
    )

    val floatValue by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_float"
    )

    val scale = 0.96f + (floatValue * 0.06f)

    Image(
        painter = painterResource(
            id = R.drawable.img
        ),
        contentDescription = "ABHYAS AI Robot",
        modifier = Modifier
            .size(145.dp)
            .scale(scale)
    )
}

@Composable
fun FeatureCard(
    emoji: String,
    title: String,
    description: String,
    buttonText: String,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(gradient)
                )
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(15.dp),
                    color = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.size(53.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = 27.sp)
                    }
                }

                Spacer(Modifier.width(13.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = description,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(13.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.18f),
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { onClick() }
            ) {
                Text(
                    text = "$buttonText  →",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 14.dp,
                        vertical = 9.dp
                    )
                )
            }
        }
    }
}

@Composable
fun DashboardBottomBar(
    onHome: () -> Unit,
    onQuiz: () -> Unit,
    onProgress: () -> Unit,
    onProfile: () -> Unit
) {
    Surface(
        color = Color(0xFF171D3B),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomItem("🏠", "Home", onHome)
            BottomItem("📝", "Quiz", onQuiz)
            BottomItem("📊", "Progress", onProgress)
            BottomItem("👤", "Profile", onProfile)
        }
    }
}

@Composable
fun BottomItem(
    emoji: String,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 20.sp)

        Spacer(Modifier.height(3.dp))

        Text(
            text = label,
            color = Color(0xFFD9DCFA),
            fontSize = 10.sp
        )
    }
}