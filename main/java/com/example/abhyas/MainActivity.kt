package com.example.abhyas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AbhyasAuthScreen()
            }
        }
    }
}

@Composable
fun AbhyasAuthScreen() {

    val context = LocalContext.current

    // App always starts with Login screen
    var showRegister by remember { mutableStateOf(false) }

    // Login fields
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // Register fields
    var registerName by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }
    var registerPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Messages
    var loginMessage by remember { mutableStateOf("") }
    var registerMessage by remember { mutableStateOf("") }

    var loginPasswordVisible by remember { mutableStateOf(false) }
    var registerPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF10142B),
            Color(0xFF242052),
            Color(0xFF171A36)
        )
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color(0xFF72F1FF),
        unfocusedBorderColor = Color.LightGray,
        focusedLabelColor = Color(0xFF72F1FF),
        unfocusedLabelColor = Color.LightGray,
        cursorColor = Color(0xFF72F1FF)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "ABHYAS",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF72F1FF)
        )

        Text(
            text = "Learn • Practice • Improve",
            fontSize = 14.sp,
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(35.dp))

        if (!showRegister) {

            // ---------------- LOGIN SCREEN ----------------

            Text(
                text = "Welcome Back!",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Login to continue your learning",
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(25.dp))

            OutlinedTextField(
                value = loginEmail,
                onValueChange = {
                    loginEmail = it
                    loginMessage = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email Address") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(15.dp))

            OutlinedTextField(
                value = loginPassword,
                onValueChange = {
                    loginPassword = it
                    loginMessage = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (loginPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            loginPasswordVisible = !loginPasswordVisible
                        }
                    ) {
                        Text(
                            if (loginPasswordVisible) "Hide" else "Show",
                            color = Color(0xFF72F1FF)
                        )
                    }
                },
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp)
            )

            if (loginMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = loginMessage,
                    color = Color(0xFFFF7777),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            Button(
                onClick = {

                    val cleanEmail = loginEmail.trim().lowercase()

                    val preferences = context.getSharedPreferences(
                        "ABHYAS_USERS",
                        Context.MODE_PRIVATE
                    )

                    val savedEmail = preferences.getString("email", null)
                    val savedPassword = preferences.getString("password", null)
                    val savedName = preferences.getString("name", null)

                    when {
                        cleanEmail.isBlank() || loginPassword.isBlank() -> {
                            loginMessage = "Please enter email and password."
                        }

                        savedEmail == null || savedPassword == null -> {
                            loginMessage =
                                "Invalid login. Please create an account."
                        }

                        savedEmail == cleanEmail &&
                                savedPassword == loginPassword -> {

                            // Save logged-in user details
                            context.getSharedPreferences(
                                "ABHYAS_PREFS",
                                Context.MODE_PRIVATE
                            ).edit()
                                .putString("username", savedName)
                                .putString("student_name", savedName)
                                .putString("email", savedEmail)
                                .apply()

                            // Dashboard opens ONLY after successful login
                            val intent = Intent(
                                context,
                                DashboardActivity::class.java
                            )

                            context.startActivity(intent)

                            if (context is ComponentActivity) {
                                context.finish()
                            }
                        }

                        else -> {
                            loginMessage =
                                "Invalid login. Please create an account."
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF536DFE)
                )
            ) {
                Text(
                    text = "LOGIN",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Don't have an account?",
                color = Color.LightGray,
                fontSize = 14.sp
            )

            TextButton(
                onClick = {
                    showRegister = true
                    loginMessage = ""
                    registerMessage = ""
                }
            ) {
                Text(
                    text = "Create Account",
                    color = Color(0xFF72F1FF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

        } else {

            // ---------------- REGISTER SCREEN ----------------

            Text(
                text = "Create Account",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Register to start learning with ABHYAS",
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(25.dp))

            OutlinedTextField(
                value = registerName,
                onValueChange = {
                    registerName = it
                    registerMessage = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Full Name") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = registerEmail,
                onValueChange = {
                    registerEmail = it
                    registerMessage = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email Address") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = registerPassword,
                onValueChange = {
                    registerPassword = it
                    registerMessage = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (registerPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            registerPasswordVisible =
                                !registerPasswordVisible
                        }
                    ) {
                        Text(
                            if (registerPasswordVisible) "Hide" else "Show",
                            color = Color(0xFF72F1FF)
                        )
                    }
                },
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    registerMessage = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Confirm Password") },
                singleLine = true,
                visualTransformation = if (confirmPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            confirmPasswordVisible =
                                !confirmPasswordVisible
                        }
                    ) {
                        Text(
                            if (confirmPasswordVisible) "Hide" else "Show",
                            color = Color(0xFF72F1FF)
                        )
                    }
                },
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp)
            )

            if (registerMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = registerMessage,
                    color = Color(0xFFFF7777),
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            Button(
                onClick = {

                    val cleanName = registerName.trim()
                    val cleanEmail = registerEmail.trim().lowercase()

                    when {
                        cleanName.isBlank() -> {
                            registerMessage = "Please enter your name."
                        }

                        !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                            registerMessage = "Enter a valid email address."
                        }

                        registerPassword.length < 6 -> {
                            registerMessage =
                                "Password must contain at least 6 characters."
                        }

                        registerPassword != confirmPassword -> {
                            registerMessage = "Passwords do not match."
                        }

                        else -> {

                            val preferences = context.getSharedPreferences(
                                "ABHYAS_USERS",
                                Context.MODE_PRIVATE
                            )

                            val existingEmail =
                                preferences.getString("email", null)

                            if (existingEmail == cleanEmail) {

                                loginEmail = cleanEmail
                                loginPassword = ""

                                registerMessage = ""
                                loginMessage = "Account already exists. Please login."

                                showRegister = false

                            } else {

                                // Save registration details
                                preferences.edit()
                                    .putString("name", cleanName)
                                    .putString("email", cleanEmail)
                                    .putString("password", registerPassword)
                                    .apply()

                                // Return to Login. Do NOT open Dashboard.
                                loginEmail = cleanEmail
                                loginPassword = ""
                                loginMessage =
                                    "Registration successful! Please login."

                                registerName = ""
                                registerEmail = ""
                                registerPassword = ""
                                confirmPassword = ""

                                showRegister = false
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF536DFE)
                )
            ) {
                Text(
                    text = "REGISTER",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            TextButton(
                onClick = {
                    showRegister = false
                    registerMessage = ""
                    loginMessage = ""
                }
            ) {
                Text(
                    text = "Already have an account? Login",
                    color = Color(0xFF72F1FF),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}