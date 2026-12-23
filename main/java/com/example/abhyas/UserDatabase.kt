package com.example.abhyas

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.MessageDigest
import java.util.UUID

class UserDatabase(context: Context) :
    SQLiteOpenHelper(context, "AbhyasUsers.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                salt TEXT NOT NULL,
                password_hash TEXT NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {}

    private fun hashPassword(password: String, salt: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest((salt + password).toByteArray(Charsets.UTF_8))

        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun registerUser(
        name: String,
        email: String,
        password: String
    ): Boolean {

        val salt = UUID.randomUUID().toString()

        val values = ContentValues().apply {
            put("name", name.trim())
            put("email", email.trim().lowercase())
            put("salt", salt)
            put("password_hash", hashPassword(password, salt))
        }

        val result = writableDatabase.insertWithOnConflict(
            "users",
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE
        )

        return result != -1L
    }

    fun loginUser(email: String, password: String): String? {

        val cursor = readableDatabase.rawQuery(
            "SELECT name, salt, password_hash FROM users WHERE email = ?",
            arrayOf(email.trim().lowercase())
        )

        cursor.use {
            if (!it.moveToFirst()) return null

            val name = it.getString(0)
            val salt = it.getString(1)
            val savedHash = it.getString(2)

            val enteredHash = hashPassword(password, salt)

            return if (savedHash == enteredHash) name else null
        }
    }

    fun emailExists(email: String): Boolean {

        val cursor = readableDatabase.rawQuery(
            "SELECT id FROM users WHERE email = ?",
            arrayOf(email.trim().lowercase())
        )

        cursor.use {
            return it.moveToFirst()
        }
    }
}