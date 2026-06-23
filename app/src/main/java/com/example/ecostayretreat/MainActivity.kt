package com.example.ecostayretreat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.ecostayretreat.database.DatabaseHelper

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Login වූ user ගේ email ගන්නවා
        val prefs = getSharedPreferences("EcoStayPrefs", Context.MODE_PRIVATE)
        val userEmail = prefs.getString("logged_email", "") ?: ""

        // Welcome message
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        if (userEmail.isNotEmpty()) {
            val dbHelper = DatabaseHelper(this)
            val userName = dbHelper.getUserName(userEmail)
            tvWelcome.text = "Welcome, $userName! 🌿"
        }

        findViewById<Button>(R.id.btnGoToRooms).setOnClickListener {
            startActivity(Intent(this, RoomListActivity::class.java))
        }

        findViewById<Button>(R.id.btnGoToActivities).setOnClickListener {
            startActivity(Intent(this, ActivityBookingActivity::class.java))
        }

        findViewById<Button>(R.id.btnGoToProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<Button>(R.id.btnGoToGreen).setOnClickListener {
            startActivity(Intent(this, GreenInitiativesActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            prefs.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}