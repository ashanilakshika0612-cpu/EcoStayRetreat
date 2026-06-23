package com.example.ecostayretreat

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ecostayretreat.R
import com.example.ecostayretreat.database.DatabaseHelper

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etName = findViewById<EditText>(R.id.etRegName)
        val etEmail = findViewById<EditText>(R.id.etRegEmail)
        val etPassword = findViewById<EditText>(R.id.etRegPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val dbHelper = DatabaseHelper(this)

        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            when {
                name.isEmpty() -> {
                    etName.error = "Name cannot be empty!"
                    etName.requestFocus()
                }
                name.length < 3 -> {
                    etName.error = "Name must be at least 3 characters!"
                    etName.requestFocus()
                }
                email.isEmpty() -> {
                    etEmail.error = "Email cannot be empty!"
                    etEmail.requestFocus()
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    etEmail.error = "Enter a valid email address!"
                    etEmail.requestFocus()
                }
                password.isEmpty() -> {
                    etPassword.error = "Password cannot be empty!"
                    etPassword.requestFocus()
                }
                password.length < 6 -> {
                    etPassword.error = "Password must be at least 6 characters!"
                    etPassword.requestFocus()
                }
                !password.any { it.isUpperCase() } -> {
                    etPassword.error = "Password must contain at least one uppercase letter!"
                    etPassword.requestFocus()
                }
                !password.any { it.isDigit() } -> {
                    etPassword.error = "Password must contain at least one number!"
                    etPassword.requestFocus()
                }
                else -> {
                    val registered = dbHelper.registerUser(name, email, password)
                    if (registered) {
                        Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Email already exists!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}