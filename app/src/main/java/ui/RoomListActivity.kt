package com.example.ecostayretreat

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ecostayretreat.adapters.RoomAdapter
import com.example.ecostayretreat.database.DatabaseHelper

class RoomListActivity : AppCompatActivity() {

    private lateinit var adapter: RoomAdapter
    private lateinit var dbHelper: DatabaseHelper
    private var userEmail = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_list)

        // User email ගන්නවා
        val prefs = getSharedPreferences("EcoStayPrefs", Context.MODE_PRIVATE)
        userEmail = prefs.getString("logged_email", "") ?: ""

        dbHelper = DatabaseHelper(this)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewRooms)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Available rooms load කරනවා
        loadRooms()

        // Filter buttons
        val radioGroup = findViewById<RadioGroup>(R.id.rgPriceFilter)
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbAll -> loadRooms()
                R.id.rbBudget -> loadRoomsByPrice(0.0, 100.0)
                R.id.rbMid -> loadRoomsByPrice(100.0, 180.0)
                R.id.rbLuxury -> loadRoomsByPrice(180.0, 9999.0)
            }
        }

        // Search box
        val etSearch = findViewById<EditText>(R.id.etRoomSearch)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterBySearch(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadRooms() {
        val rooms = dbHelper.getAvailableRooms()
        adapter = RoomAdapter(rooms, userEmail)
        findViewById<RecyclerView>(R.id.recyclerViewRooms).adapter = adapter
    }

    private fun loadRoomsByPrice(min: Double, max: Double) {
        val rooms = dbHelper.getRoomsByPrice(min, max)
        adapter = RoomAdapter(rooms, userEmail)
        findViewById<RecyclerView>(R.id.recyclerViewRooms).adapter = adapter
    }

    private fun filterBySearch(query: String) {
        val allRooms = dbHelper.getAvailableRooms()
        val filtered = allRooms.filter {
            it.type.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
        }
        adapter = RoomAdapter(ArrayList(filtered), userEmail)
        findViewById<RecyclerView>(R.id.recyclerViewRooms).adapter = adapter
    }
}