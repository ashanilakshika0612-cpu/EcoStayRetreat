package com.example.ecostayretreat

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.ecostayretreat.database.DatabaseHelper

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val prefs = getSharedPreferences("EcoStayPrefs", Context.MODE_PRIVATE)
        val userEmail = prefs.getString("logged_email", "") ?: ""

        val dbHelper = DatabaseHelper(this)
        val userName = dbHelper.getUserName(userEmail)

        findViewById<TextView>(R.id.tvProfileName).text = "Name: $userName"
        findViewById<TextView>(R.id.tvProfileEmail).text = "Email: $userEmail"

        // Booking history load කරනවා
        val bookings = dbHelper.getUserBookings(userEmail)
        val listView = findViewById<ListView>(R.id.lvBookingHistory)

        if (bookings.isEmpty()) {
            bookings.add("No bookings yet.")
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, bookings)
        listView.adapter = adapter
    }
}