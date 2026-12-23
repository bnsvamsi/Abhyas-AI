package com.example.abhyas

data class QuizQuestion(
    val id: Int,
    val subject: String,
    val topic: String,
    val difficulty: Int,
    val question: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val keywords: List<String>
)

object QuestionBank {

    val subjects = listOf(
        "Python",
        "Java",
        "C Programming",
        "C++",
        "HTML",
        "CSS",
        "JavaScript"
    )

    private data class QuestionTemplate(
        val topic: String,
        val question: String,
        val options: List<String>,
        val answer: Int,
        val explanation: String,
        val keywords: List<String>
    )

    private val templates = mapOf(

        "Python" to listOf(
            QuestionTemplate("Basics", "Who developed Python?",
                listOf("Dennis Ritchie", "Guido van Rossum", "James Gosling", "Bjarne Stroustrup"),
                1, "Python was developed by Guido van Rossum.", listOf("Guido", "Python")),

            QuestionTemplate("Variables", "Which is a valid Python variable?",
                listOf("2name", "my-name", "my_name", "class"),
                2, "Variable names can contain underscores.", listOf("variable", "underscore")),

            QuestionTemplate("Data Types", "Which type stores True or False?",
                listOf("int", "str", "bool", "float"),
                2, "bool stores Boolean values.", listOf("bool", "Boolean")),

            QuestionTemplate("Output", "Which function displays output?",
                listOf("show()", "display()", "print()", "write()"),
                2, "print() displays output.", listOf("print", "output")),

            QuestionTemplate("Input", "Which function accepts user input?",
                listOf("scan()", "input()", "read()", "get()"),
                1, "input() reads user input.", listOf("input", "user")),

            QuestionTemplate("Operators", "What is 5 + 3?",
                listOf("2", "8", "15", "53"),
                1, "The + operator performs addition.", listOf("addition", "operator")),

            QuestionTemplate("Loops", "Which keyword creates a for loop?",
                listOf("repeat", "loop", "for", "iterate"),
                2, "for iterates over a sequence.", listOf("for", "loop")),

            QuestionTemplate("Conditions", "Which keyword checks a condition?",
                listOf("if", "check", "when", "case"),
                0, "if executes code when a condition is true.", listOf("if", "condition")),

            QuestionTemplate("Strings", "Which type stores text?",
                listOf("int", "float", "str", "bool"),
                2, "str stores text.", listOf("string", "text")),

            QuestionTemplate("Lists", "Which symbol creates a Python list?",
                listOf("{}", "[]", "()", "<>"),
                1, "Square brackets create lists.", listOf("list", "brackets"))
        ),

        "Java" to listOf(
            QuestionTemplate("Basics", "Who developed Java?",
                listOf("James Gosling", "Dennis Ritchie", "Guido van Rossum", "Bjarne Stroustrup"),
                0, "James Gosling led Java development.", listOf("Java", "Gosling")),

            QuestionTemplate("Basics", "Which keyword declares a class?",
                listOf("define", "class", "struct", "object"),
                1, "class declares a Java class.", listOf("class")),

            QuestionTemplate("Variables", "Which type stores whole numbers?",
                listOf("int", "String", "boolean", "char"),
                0, "int stores integer values.", listOf("int", "integer")),

            QuestionTemplate("Output", "Which statement prints text?",
                listOf("System.out.println()", "print()", "echo()", "display()"),
                0, "System.out.println prints text.", listOf("println", "output")),

            QuestionTemplate("Strings", "Which class represents text?",
                listOf("Text", "String", "Character", "Words"),
                1, "String represents a sequence of characters.", listOf("String", "text")),

            QuestionTemplate("Conditions", "Which keyword starts a condition?",
                listOf("if", "for", "new", "void"),
                0, "if checks a condition.", listOf("if", "condition")),

            QuestionTemplate("Loops", "Which loop executes while a condition is true?",
                listOf("while", "class", "switch", "return"),
                0, "while repeats while its condition is true.", listOf("while", "loop")),

            QuestionTemplate("OOP", "Which concept hides internal implementation?",
                listOf("Encapsulation", "Compilation", "Iteration", "Casting"),
                0, "Encapsulation bundles data and methods.", listOf("encapsulation", "data")),

            QuestionTemplate("Methods", "Which keyword returns no value?",
                listOf("static", "void", "int", "return"),
                1, "void indicates no return value.", listOf("void")),

            QuestionTemplate("Arrays", "What is the first array index in Java?",
                listOf("0", "1", "-1", "2"),
                0, "Java arrays use zero-based indexing.", listOf("array", "index"))
        ),

        "C Programming" to listOf(
            QuestionTemplate("Basics", "Who developed C?",
                listOf("Dennis Ritchie", "James Gosling", "Guido van Rossum", "Ken Thompson"),
                0, "Dennis Ritchie developed C.", listOf("Dennis", "Ritchie")),

            QuestionTemplate("Output", "Which function prints output in C?",
                listOf("print()", "printf()", "cout", "display()"),
                1, "printf() displays formatted output.", listOf("printf", "output")),

            QuestionTemplate("Input", "Which function reads formatted input?",
                listOf("scanf()", "input()", "read()", "cin"),
                0, "scanf() reads formatted input.", listOf("scanf", "input")),

            QuestionTemplate("Variables", "Which type stores an integer?",
                listOf("int", "float", "char", "void"),
                0, "int stores whole numbers.", listOf("int", "integer")),

            QuestionTemplate("Headers", "Which header declares printf()?",
                listOf("stdio.h", "math.h", "string.h", "stdlib.h"),
                0, "stdio.h declares standard input/output functions.", listOf("stdio", "printf")),

            QuestionTemplate("Conditions", "Which keyword checks a condition?",
                listOf("if", "loop", "define", "include"),
                0, "if executes code based on a condition.", listOf("if", "condition")),

            QuestionTemplate("Loops", "Which loop executes at least once?",
                listOf("do-while", "while", "for", "none"),
                0, "do-while checks its condition after execution.", listOf("do-while", "loop")),

            QuestionTemplate("Operators", "Which operator gives the remainder?",
                listOf("/", "%", "*", "+"),
                1, "The modulo operator % returns the remainder.", listOf("modulo", "remainder")),

            QuestionTemplate("Arrays", "What is the first array index in C?",
                listOf("0", "1", "-1", "2"),
                0, "C arrays start at index zero.", listOf("array", "zero")),

            QuestionTemplate("Functions", "Which keyword returns a value from a function?",
                listOf("return", "break", "continue", "goto"),
                0, "return sends a value back to the caller.", listOf("return", "function"))
        ),

        "C++" to listOf(
            QuestionTemplate("Basics", "Who developed C++?",
                listOf("Bjarne Stroustrup", "Dennis Ritchie", "James Gosling", "Guido van Rossum"),
                0, "Bjarne Stroustrup developed C++.", listOf("Bjarne", "Stroustrup")),

            QuestionTemplate("Output", "Which object prints output in C++?",
                listOf("cout", "cin", "printf", "input"),
                0, "cout sends output to the console.", listOf("cout", "output")),

            QuestionTemplate("Input", "Which object reads console input?",
                listOf("cout", "cin", "print", "read"),
                1, "cin reads input from the console.", listOf("cin", "input")),

            QuestionTemplate("Classes", "Which keyword defines a class?",
                listOf("class", "structs", "object", "define"),
                0, "class defines a class.", listOf("class")),

            QuestionTemplate("OOP", "Which concept allows one class to inherit another?",
                listOf("Inheritance", "Compilation", "Iteration", "Casting"),
                0, "Inheritance allows a class to reuse another class's features.", listOf("inheritance")),

            QuestionTemplate("Polymorphism", "What does polymorphism mean?",
                listOf("Many forms", "One variable", "Data storage", "Looping"),
                0, "Polymorphism means one interface can have multiple forms.", listOf("polymorphism", "forms")),

            QuestionTemplate("Functions", "What is function overloading?",
                listOf("Same name with different parameters", "Deleting functions", "No parameters", "Looping"),
                0, "Overloaded functions share a name but differ in parameters.", listOf("overloading", "parameters")),

            QuestionTemplate("Pointers", "Which operator gets an address?",
                listOf("&", "*", "%", "#"),
                0, "The address-of operator is &.", listOf("address", "pointer")),

            QuestionTemplate("Loops", "Which loop repeats while a condition is true?",
                listOf("while", "class", "switch", "return"),
                0, "while repeats based on its condition.", listOf("while", "loop")),

            QuestionTemplate("STL", "Which STL container stores dynamic sequences?",
                listOf("vector", "if", "while", "return"),
                0, "vector is a dynamic sequence container.", listOf("vector", "STL"))
        ),

        "HTML" to listOf(
            QuestionTemplate("Basics", "What does HTML stand for?",
                listOf("HyperText Markup Language", "HighText Machine Language", "Hyper Tool Multi Language", "Home Text Markup Language"),
                0, "HTML stands for HyperText Markup Language.", listOf("HyperText", "Markup")),

            QuestionTemplate("Tags", "Which tag creates a paragraph?",
                listOf("<p>", "<h1>", "<br>", "<img>"),
                0, "The p tag defines a paragraph.", listOf("paragraph", "p")),

            QuestionTemplate("Headings", "Which tag represents the largest standard heading?",
                listOf("<h1>", "<h6>", "<head>", "<title>"),
                0, "h1 is the highest-level heading.", listOf("h1", "heading")),

            QuestionTemplate("Links", "Which tag creates a hyperlink?",
                listOf("<a>", "<linktext>", "<href>", "<url>"),
                0, "The a tag creates hyperlinks.", listOf("anchor", "link")),

            QuestionTemplate("Images", "Which tag displays an image?",
                listOf("<img>", "<image>", "<picturetext>", "<src>"),
                0, "The img tag embeds an image.", listOf("img", "image")),

            QuestionTemplate("Lists", "Which tag creates an ordered list?",
                listOf("<ol>", "<ul>", "<li>", "<dl>"),
                0, "ol creates a numbered list.", listOf("ordered", "list")),

            QuestionTemplate("Forms", "Which tag creates a form?",
                listOf("<form>", "<input>", "<button>", "<label>"),
                0, "The form element groups form controls.", listOf("form")),

            QuestionTemplate("Attributes", "Which attribute provides an image alternative text?",
                listOf("alt", "src", "href", "title"),
                0, "alt provides alternative text.", listOf("alt", "accessibility")),

            QuestionTemplate("Structure", "Which element contains page metadata?",
                listOf("<head>", "<body>", "<footer>", "<main>"),
                0, "head contains metadata and linked resources.", listOf("head", "metadata")),

            QuestionTemplate("Tables", "Which tag defines a table row?",
                listOf("<tr>", "<td>", "<th>", "<table>"),
                0, "tr defines a table row.", listOf("tr", "row"))
        ),

        "CSS" to listOf(
            QuestionTemplate("Basics", "What does CSS stand for?",
                listOf("Cascading Style Sheets", "Computer Style System", "Creative Sheet Syntax", "Colorful Style Sheets"),
                0, "CSS means Cascading Style Sheets.", listOf("Cascading", "Style")),

            QuestionTemplate("Colors", "Which property changes text color?",
                listOf("color", "background", "font", "text-style"),
                0, "color sets the foreground text color.", listOf("color", "text")),

            QuestionTemplate("Background", "Which property sets background color?",
                listOf("background-color", "font-color", "text-color", "border-color"),
                0, "background-color sets an element's background.", listOf("background", "color")),

            QuestionTemplate("Selectors", "Which selector targets an ID?",
                listOf("#", ".", "*", "&"),
                0, "# selects an element by ID.", listOf("id", "selector")),

            QuestionTemplate("Selectors", "Which selector targets a class?",
                listOf(".", "#", "*", "@"),
                0, ". selects elements by class.", listOf("class", "selector")),

            QuestionTemplate("Spacing", "Which property controls space inside an element?",
                listOf("padding", "margin", "outline", "display"),
                0, "padding controls inner spacing.", listOf("padding", "spacing")),

            QuestionTemplate("Spacing", "Which property controls outer spacing?",
                listOf("margin", "padding", "width", "height"),
                0, "margin controls outer spacing.", listOf("margin", "spacing")),

            QuestionTemplate("Layout", "Which display value enables flex layout?",
                listOf("flex", "block", "inline", "none"),
                0, "display: flex enables Flexbox.", listOf("flex", "layout")),

            QuestionTemplate("Borders", "Which property sets border thickness and style?",
                listOf("border", "padding", "margin", "outline-offset"),
                0, "border controls an element's border.", listOf("border")),

            QuestionTemplate("Text", "Which property aligns text?",
                listOf("text-align", "font-size", "line-height", "letter-spacing"),
                0, "text-align controls horizontal text alignment.", listOf("text-align", "alignment"))
        ),

        "JavaScript" to listOf(
            QuestionTemplate("Basics", "Which keyword declares a block-scoped variable?",
                listOf("let", "print", "echo", "include"),
                0, "let declares a block-scoped variable.", listOf("let", "variable")),

            QuestionTemplate("Output", "Which method writes to the browser console?",
                listOf("console.log()", "print()", "echo()", "writeConsole()"),
                0, "console.log() writes messages to the console.", listOf("console", "log")),

            QuestionTemplate("Variables", "Which keyword declares a constant?",
                listOf("const", "var", "let", "static"),
                0, "const declares a variable that cannot be reassigned.", listOf("const", "constant")),

            QuestionTemplate("Data Types", "Which value represents no intentional value?",
                listOf("null", "true", "1", "text"),
                0, "null represents an intentional absence of value.", listOf("null")),

            QuestionTemplate("Functions", "Which keyword declares a function?",
                listOf("function", "method", "define", "func"),
                0, "function declares a function.", listOf("function")),

            QuestionTemplate("Conditions", "Which keyword starts a conditional statement?",
                listOf("if", "for", "new", "class"),
                0, "if checks a condition.", listOf("if", "condition")),

            QuestionTemplate("Loops", "Which loop is commonly used to iterate over an array?",
                listOf("for", "switch", "class", "try"),
                0, "for can iterate over array elements.", listOf("for", "array")),

            QuestionTemplate("Arrays", "Which method adds an item to the end of an array?",
                listOf("push()", "pop()", "shift()", "slice()"),
                0, "push() adds an element at the end.", listOf("push", "array")),

            QuestionTemplate("DOM", "Which method selects an element by its ID?",
                listOf("getElementById()", "queryClass()", "selectTag()", "getByName()"),
                0, "getElementById selects an element using its ID.", listOf("DOM", "getElementById")),

            QuestionTemplate("Operators", "Which operator checks strict equality?",
                listOf("===", "=", "!=", "+"),
                0, "=== compares values without type conversion.", listOf("strict", "equality"))
        )
    )

    private fun createQuestions(): List<QuizQuestion> {
        val result = mutableListOf<QuizQuestion>()
        var id = 1

        subjects.forEach { subject ->
            val subjectTemplates = templates[subject] ?: emptyList()

            repeat(60) { index ->
                val difficulty = when {
                    index < 10 -> 0
                    index < 30 -> 1
                    else -> 2
                }

                val template = subjectTemplates[index % subjectTemplates.size]

                val levelName = when (difficulty) {
                    0 -> "Easy"
                    1 -> "Medium"
                    else -> "Hard"
                }

                val questionText = when (difficulty) {
                    0 -> template.question
                    1 -> "($levelName) ${template.question}"
                    else -> "(Advanced - $subject) ${template.question}"
                }

                result.add(
                    QuizQuestion(
                        id = id++,
                        subject = subject,
                        topic = template.topic,
                        difficulty = difficulty,
                        question = questionText,
                        options = template.options,
                        correctAnswer = template.options[template.answer],
                        explanation = template.explanation,
                        keywords = template.keywords
                    )
                )
            }
        }

        return result
    }

    val questions: List<QuizQuestion> = createQuestions()

    fun getTopics(subject: String): List<String> {
        return questions
            .filter { it.subject == subject }
            .map { it.topic }
            .distinct()
    }

    fun getQuestions(
        subject: String,
        topic: String
    ): List<QuizQuestion> {
        return questions.filter {
            it.subject == subject &&
                    (topic == "All Topics" || it.topic == topic)
        }
    }

    fun getQuestionsByDifficulty(
        subject: String,
        topic: String,
        difficulty: Int
    ): List<QuizQuestion> {
        return getQuestions(subject, topic).filter {
            it.difficulty == difficulty
        }
    }
}