
package com.example.abhyas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class RegisterActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                RegisterScreen(
                    onRegistrationSuccess = {
                        val intent = Intent(
                            this,
                            MainActivity::class.java
                        )

                        intent.flags =
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP

                        startActivity(intent)
                        finish()
                    },
                    onBackToLogin = {
                        val intent = Intent(
                            this,
                            MainActivity::class.java
                        )

                        intent.flags =
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP

                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun RegisterScreen(
    onRegistrationSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {

    val context = androidx.compose.ui.platform.LocalContext.current

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(true) }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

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
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF10142B),
                        Color(0xFF242052),
                        Color(0xFF171A36)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "ABHYAS",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF72F1FF)
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Create Your Account",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Text(
            text = "Join ABHYAS and start learning",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                message = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Full Name") },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                message = ""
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
            value = password,
            onValueChange = {
                password = it
                message = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Text(
                        if (passwordVisible) "Hide" else "Show",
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
                message = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Confirm Password") },
            singleLine = true,
            visualTransformation = if (confirmVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(
                    onClick = {
                        confirmVisible = !confirmVisible
                    }
                ) {
                    Text(
                        if (confirmVisible) "Hide" else "Show",
                        color = Color(0xFF72F1FF)
                    )
                }
            },
            colors = fieldColors,
            shape = RoundedCornerShape(14.dp)
        )

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = if (isError) {
                    Color(0xFFFF7777)
                } else {
                    Color(0xFF72F1FF)
                },
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                val cleanName = name.trim()
                val cleanEmail = email.trim().lowercase()

                when {

                    cleanName.isBlank() -> {
                        message = "Please enter your name."
                        isError = true
                    }

                    !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                        message = "Enter a valid email address."
                        isError = true
                    }

                    password.length < 6 -> {
                        message = "Password must contain at least 6 characters."
                        isError = true
                    }

                    password != confirmPassword -> {
                        message = "Passwords do not match."
                        isError = true
                    }

                    else -> {

                        val prefs = context.getSharedPreferences(
                            "ABHYAS_USERS",
                            Context.MODE_PRIVATE
                        )

                        val existingEmail =
                            prefs.getString("email", null)

                        if (existingEmail?.trim()?.lowercase() == cleanEmail) {

                            Toast.makeText(
                                context,
                                "Account already exists. Redirecting to Login...",
                                Toast.LENGTH_LONG
                            ).show()

                            onBackToLogin()

                        } else {

                            prefs.edit()
                                .putString("name", cleanName)
                                .putString("email", cleanEmail)
                                .putString("password", password)
                                .apply()

                            isError = false
                            onRegistrationSuccess()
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
            onClick = onBackToLogin
        ) {
            Text(
                text = "Already have an account? Login",
                color = Color(0xFF72F1FF),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
