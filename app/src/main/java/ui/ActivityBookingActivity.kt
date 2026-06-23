package com.example.ecostayretreat

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ecostayretreat.adapters.ActivityAdapter
import com.example.ecostayretreat.database.DatabaseHelper

class ActivityBookingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        val prefs = getSharedPreferences("EcoStayPrefs", Context.MODE_PRIVATE)
        val userEmail = prefs.getString("logged_email", "") ?: ""

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewActivities)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val dbHelper = DatabaseHelper(this)
        val activities = dbHelper.getAllActivities()

        // userEmail pass කරනවා
        val adapter = ActivityAdapter(activities, userEmail)
        recyclerView.adapter = adapter
    }
}