package com.example.abhyas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class StudentDetailsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val name = intent.getStringExtra("student_name") ?: ""
        val email = intent.getStringExtra("student_email") ?: ""

        setContent {
            StudentDetailsScreen(
                initialName = name,
                initialEmail = email
            ) { studentName, studentEmail, level, branch, year, subjects ->

                val prefs = getSharedPreferences(
                    "ABHYAS_USERS",
                    MODE_PRIVATE
                )

                prefs.edit()
                    .putString("name", studentName)
                    .putString("email", studentEmail)
                    .putString("education_level", level)
                    .putString("branch", branch)
                    .putString("year", year)
                    .putString("subjects", subjects.joinToString(","))
                    .apply()

                Toast.makeText(
                    this,
                    "Student details saved successfully!",
                    Toast.LENGTH_SHORT
                ).show()

                val intent = Intent(
                    this,
                    DashboardActivity::class.java
                )

                intent.putExtra("student_name", studentName)
                intent.putExtra("student_email", studentEmail)

                startActivity(intent)
                finish()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailsScreen(
    initialName: String,
    initialEmail: String,
    onSubmit: (
        String, String, String, String, String, List<String>
    ) -> Unit
) {

    val context = LocalContext.current

    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var level by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }

    val selectedSubjects = remember {
        mutableStateListOf<String>()
    }

    // UG and PG categories
    val levels = listOf("UG", "PG")

    // Branches based on selected category
    val branches = when (level) {

        "UG" -> listOf(
            "B.Tech CSE",
            "B.Tech ECE",
            "B.Tech EEE",
            "B.Tech Mechanical",
            "B.Tech Civil",
            "B.Tech AI & ML",
            "B.Tech Data Science",
            "B.Tech IT",
            "BCA",
            "B.Sc Computer Science",
            "B.Com",
            "BBA",
            "BA"
        )

        "PG" -> listOf(
            "M.Tech CSE",
            "M.Tech ECE",
            "M.Tech EEE",
            "M.Tech Mechanical",
            "M.Tech Civil",
            "MCA",
            "MBA",
            "M.Sc Computer Science",
            "M.Sc Mathematics",
            "M.Com",
            "MA"
        )

        else -> emptyList()
    }

    // Year options
    val years = when (level) {
        "UG" -> listOf(
            "1st Year",
            "2nd Year",
            "3rd Year",
            "4th Year"
        )

        "PG" -> listOf(
            "1st Year",
            "2nd Year"
        )

        else -> emptyList()
    }

    // Subject options based on branch
    val subjects = when (branch) {

        "B.Tech CSE", "B.Tech IT" -> listOf(
            "C Programming",
            "C++ Programming",
            "Java Programming",
            "Python Programming",
            "Data Structures",
            "DBMS",
            "Computer Architecture (CA)",
            "Digital Logic Design (DLD)",
            "Operating Systems",
            "Computer Networks",
            "Software Engineering",
            "Web Technologies",
            "Object Oriented Programming",
            "Design and Analysis of Algorithms",
            "Discrete Mathematics",
            "Engineering Mathematics",
            "Theory of Computation",
            "Compiler Design",
            "Artificial Intelligence",
            "Machine Learning",
            "Cyber Security"
        )

        "B.Tech ECE" -> listOf(
            "Electronic Devices",
            "Digital Electronics",
            "Analog Circuits",
            "Signals and Systems",
            "Communication Systems",
            "Microprocessors",
            "VLSI Design",
            "Control Systems",
            "C Programming",
            "Engineering Mathematics"
        )

        "B.Tech EEE" -> listOf(
            "Electrical Circuits",
            "Electrical Machines",
            "Power Systems",
            "Power Electronics",
            "Control Systems",
            "Electrical Measurements",
            "Digital Electronics",
            "C Programming",
            "Engineering Mathematics"
        )

        "B.Tech Mechanical" -> listOf(
            "Engineering Mechanics",
            "Thermodynamics",
            "Fluid Mechanics",
            "Manufacturing Technology",
            "Machine Design",
            "Strength of Materials",
            "Heat Transfer",
            "Engineering Mathematics"
        )

        "B.Tech Civil" -> listOf(
            "Structural Engineering",
            "Surveying",
            "Geotechnical Engineering",
            "Fluid Mechanics",
            "Concrete Technology",
            "Transportation Engineering",
            "Environmental Engineering",
            "Engineering Mathematics"
        )

        "B.Tech AI & ML" -> listOf(
            "C Programming",
            "Python Programming",
            "Java Programming",
            "Data Structures",
            "DBMS",
            "Computer Architecture",
            "Artificial Intelligence",
            "Machine Learning",
            "Deep Learning",
            "Statistics",
            "Computer Networks"
        )

        "B.Tech Data Science" -> listOf(
            "C Programming",
            "Python Programming",
            "Data Structures",
            "DBMS",
            "Statistics",
            "Data Analytics",
            "Machine Learning",
            "Data Visualization",
            "Mathematics"
        )

        "BCA" -> listOf(
            "C Programming",
            "C++ Programming",
            "Java Programming",
            "Python Programming",
            "Data Structures",
            "DBMS",
            "Computer Networks",
            "Operating Systems",
            "Mathematics"
        )

        "B.Sc Computer Science" -> listOf(
            "C Programming",
            "C++ Programming",
            "Java Programming",
            "Python Programming",
            "Data Structures",
            "DBMS",
            "Mathematics",
            "Computer Networks"
        )

        "B.Com" -> listOf(
            "Financial Accounting",
            "Business Economics",
            "Corporate Accounting",
            "Business Law",
            "Finance",
            "Taxation"
        )

        "BBA" -> listOf(
            "Management",
            "Marketing",
            "Finance",
            "Human Resources",
            "Business Economics",
            "Accounting"
        )

        "BA" -> listOf(
            "English",
            "History",
            "Economics",
            "Political Science",
            "Sociology"
        )

        "M.Tech CSE", "MCA" -> listOf(
            "Advanced C Programming",
            "Advanced C++",
            "Java Programming",
            "Python Programming",
            "Advanced Data Structures",
            "Advanced DBMS",
            "Advanced Computer Architecture",
            "Advanced Operating Systems",
            "Computer Networks",
            "Software Engineering",
            "Cloud Computing",
            "Artificial Intelligence",
            "Machine Learning",
            "Cyber Security"
        )

        "M.Tech ECE" -> listOf(
            "Advanced Digital Electronics",
            "VLSI Design",
            "Advanced Communication Systems",
            "Signal Processing",
            "Embedded Systems",
            "Advanced Microprocessors"
        )

        "M.Tech EEE" -> listOf(
            "Advanced Power Systems",
            "Power Electronics",
            "Electrical Drives",
            "Control Systems",
            "Smart Grid Technology"
        )

        "M.Tech Mechanical" -> listOf(
            "Advanced Thermodynamics",
            "Advanced Machine Design",
            "Robotics",
            "CAD/CAM",
            "Advanced Manufacturing"
        )

        "M.Tech Civil" -> listOf(
            "Advanced Structural Engineering",
            "Advanced Geotechnical Engineering",
            "Construction Management",
            "Advanced Transportation Engineering"
        )

        "M.Sc Computer Science" -> listOf(
            "Advanced Programming",
            "Python Programming",
            "Java Programming",
            "Data Structures",
            "DBMS",
            "Computer Networks",
            "Artificial Intelligence",
            "Machine Learning"
        )

        "M.Sc Mathematics" -> listOf(
            "Advanced Mathematics",
            "Linear Algebra",
            "Real Analysis",
            "Numerical Methods",
            "Statistics"
        )

        "MBA" -> listOf(
            "Marketing Management",
            "Financial Management",
            "Human Resource Management",
            "Business Analytics",
            "Operations Management",
            "Business Economics"
        )

        "M.Com" -> listOf(
            "Advanced Accounting",
            "Financial Management",
            "Corporate Finance",
            "Business Economics",
            "Taxation"
        )

        "MA" -> listOf(
            "Advanced English",
            "History",
            "Economics",
            "Political Science",
            "Sociology"
        )

        else -> emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFE8EAFD),
                        Color.White
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Text(
            text = "ABHYAS",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3949AB)
        )

        Text(
            text = "Student Details",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Select your education details to get a personalised learning experience.",
            color = Color.Gray
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Student Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Education category
        DropdownField(
            label = "Education Category",
            options = levels,
            selected = level,
            onSelected = {
                level = it
                branch = ""
                year = ""
                selectedSubjects.clear()
            }
        )

        // Branch selection
        if (level.isNotEmpty()) {

            DropdownField(
                label = "Select Branch",
                options = branches,
                selected = branch,
                onSelected = {
                    branch = it
                    selectedSubjects.clear()
                }
            )
        }

        // Year selection
        if (branch.isNotEmpty()) {

            DropdownField(
                label = "Select Year",
                options = years,
                selected = year,
                onSelected = { year = it }
            )
        }

        // Subject selection
        if (subjects.isNotEmpty()) {

            Text(
                text = "Select Your Subjects",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Choose the subjects you want to learn.",
                color = Color.Gray,
                fontSize = 13.sp
            )

            subjects.forEach { subject ->

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Checkbox(
                        checked = subject in selectedSubjects,
                        onCheckedChange = { checked ->

                            if (checked) {
                                selectedSubjects.add(subject)
                            } else {
                                selectedSubjects.remove(subject)
                            }
                        }
                    )

                    Text(
                        text = subject,
                        modifier = Modifier.padding(top = 12.dp),
                        fontSize = 15.sp
                    )
                }
            }
        }

        Button(
            onClick = {

                when {
                    name.isBlank() -> {
                        Toast.makeText(
                            context,
                            "Enter your name",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    email.isBlank() -> {
                        Toast.makeText(
                            context,
                            "Enter your email",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    level.isBlank() -> {
                        Toast.makeText(
                            context,
                            "Select education category",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    branch.isBlank() -> {
                        Toast.makeText(
                            context,
                            "Select your branch",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    year.isBlank() -> {
                        Toast.makeText(
                            context,
                            "Select your year",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    selectedSubjects.isEmpty() -> {
                        Toast.makeText(
                            context,
                            "Select at least one subject",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    else -> {
                        onSubmit(
                            name.trim(),
                            email.trim(),
                            level,
                            branch,
                            year,
                            selectedSubjects.toList()
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF3949AB)
            )
        ) {
            Text(
                text = "SAVE DETAILS",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    label: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {

    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        }
    ) {

        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {

            options.forEach { option ->

                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}