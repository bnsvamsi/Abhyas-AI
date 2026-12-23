package com.example.abhyas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

private val ProfileNavy = Color(0xFF10152F)
private val ProfilePurple = Color(0xFF6554D9)
private val ProfileCard = Color(0xFF202747)

class ProfileActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(
            "ABHYAS_PREFS",
            MODE_PRIVATE
        )

        val initialName = prefs.getString(
            "username",
            "Student"
        ) ?: "Student"

        val initialEmail = prefs.getString(
            "email",
            ""
        ) ?: ""

        setContent {
            MaterialTheme {
                ProfileScreen(
                    savedName = initialName,
                    savedEmail = initialEmail,
                    onSave = { updatedName ->
                        saveProfile(updatedName)
                    },
                    onSignOut = {
                        signOut()
                    },
                    onBack = {
                        finish()
                    }
                )
            }
        }
    }

    private fun saveProfile(updatedName: String) {
        val cleanName = updatedName.trim()

        if (cleanName.isEmpty()) {
            Toast.makeText(
                this,
                "Please enter your name",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Save updated profile
        getSharedPreferences(
            "ABHYAS_PREFS",
            MODE_PRIVATE
        ).edit()
            .putString("username", cleanName)
            .putString("student_name", cleanName)
            .apply()

        // Update registered profile name too
        getSharedPreferences(
            "ABHYAS_USERS",
            MODE_PRIVATE
        ).edit()
            .putString("name", cleanName)
            .apply()

        Toast.makeText(
            this,
            "Profile updated successfully!",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun signOut() {
        // Clear only session/profile preferences.
        // Registered account details remain saved.
        getSharedPreferences(
            "ABHYAS_PREFS",
            MODE_PRIVATE
        ).edit()
            .clear()
            .apply()

        val intent = Intent(
            this,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        finish()
    }
}

@Composable
fun ProfileScreen(
    savedName: String,
    savedEmail: String,
    onSave: (String) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember(savedName) {
        mutableStateOf(savedName)
    }

    var showSignOutDialog by remember {
        mutableStateOf(false)
    }

    val background = Brush.verticalGradient(
        colors = listOf(
            ProfileNavy,
            Color(0xFF191D43),
            Color(0xFF30235F)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text(
                        "← Back",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    "My Profile",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(25.dp))

            // Profile avatar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ProfileCard
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(25.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(95.dp),
                        shape = CircleShape,
                        color = ProfilePurple
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "👤",
                                fontSize = 43.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(15.dp))

                    Text(
                        name.ifBlank { "Student" },
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "ABHYAS Student",
                        color = Color(0xFFBDB5FF),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "Personal Information",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(15.dp))

            // Editable name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Student Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = ProfilePurple,
                    unfocusedBorderColor = Color(0xFF77799D),
                    focusedLabelColor = Color(0xFFBDB5FF),
                    unfocusedLabelColor = Color(0xFFBEC5E8),
                    cursorColor = Color.White
                )
            )

            Spacer(Modifier.height(15.dp))

            // Email
            OutlinedTextField(
                value = savedEmail,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email Address") },
                enabled = false,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Color(0xFFBEC5E8),
                    disabledBorderColor = Color(0xFF77799D),
                    disabledLabelColor = Color(0xFFBEC5E8)
                )
            )

            Spacer(Modifier.height(22.dp))

            // Save button
            Button(
                onClick = {
                    onSave(name)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ProfilePurple
                )
            ) {
                Text(
                    "💾 Save Profile",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(15.dp))

            // Sign out button
            Button(
                onClick = {
                    showSignOutDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE5484D)
                )
            ) {
                Text(
                    "🚪 Sign Out",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }

    // Confirmation dialog
    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = {
                showSignOutDialog = false
            },
            title = {
                Text("Sign Out?")
            },
            text = {
                Text(
                    "Are you sure you want to sign out of ABHYAS?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    }
                ) {
                    Text(
                        "Yes, Sign Out",
                        color = Color(0xFFE5484D)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            },
            containerColor = Color(0xFF252B4B),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFBEC5E8)
        )
    }
}