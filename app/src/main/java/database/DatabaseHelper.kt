package com.example.ecostayretreat.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.ecostayretreat.models.ActivityItem
import com.example.ecostayretreat.models.Room

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "EcoStayRetreat.db"
        private const val DATABASE_VERSION = 2  // ← version එක 2 කරන්න

        const val TABLE_USERS = "users"
        const val TABLE_ROOMS = "rooms"
        const val TABLE_ACTIVITIES = "activities"
        const val TABLE_BOOKINGS = "bookings"  // ← නව table

        const val COL_USER_ID = "user_id"
        const val COL_USER_NAME = "name"
        const val COL_USER_EMAIL = "email"
        const val COL_USER_PASSWORD = "password"

        const val COL_ROOM_ID = "room_id"
        const val COL_ROOM_TYPE = "type"
        const val COL_ROOM_DESC = "description"
        const val COL_ROOM_PRICE = "price"
        const val COL_ROOM_AVAIL = "availability"

        const val COL_ACT_ID = "activity_id"
        const val COL_ACT_TITLE = "title"
        const val COL_ACT_DESC = "description"
        const val COL_ACT_DATE = "date"
        const val COL_ACT_PRICE = "price"

        const val COL_BOOKING_ID = "booking_id"
        const val COL_BOOKING_USER_EMAIL = "user_email"
        const val COL_BOOKING_TYPE = "booking_type"
        const val COL_BOOKING_NAME = "booking_name"
        const val COL_BOOKING_PRICE = "booking_price"
        const val COL_BOOKING_DATE = "booking_date"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createUsers = """CREATE TABLE $TABLE_USERS (
            $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_USER_NAME TEXT,
            $COL_USER_EMAIL TEXT UNIQUE,
            $COL_USER_PASSWORD TEXT)"""

        val createRooms = """CREATE TABLE $TABLE_ROOMS (
            $COL_ROOM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_ROOM_TYPE TEXT,
            $COL_ROOM_DESC TEXT,
            $COL_ROOM_PRICE REAL,
            $COL_ROOM_AVAIL INTEGER)"""

        val createActivities = """CREATE TABLE $TABLE_ACTIVITIES (
            $COL_ACT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_ACT_TITLE TEXT,
            $COL_ACT_DESC TEXT,
            $COL_ACT_DATE TEXT,
            $COL_ACT_PRICE REAL)"""

        val createBookings = """CREATE TABLE $TABLE_BOOKINGS (
            $COL_BOOKING_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_BOOKING_USER_EMAIL TEXT,
            $COL_BOOKING_TYPE TEXT,
            $COL_BOOKING_NAME TEXT,
            $COL_BOOKING_PRICE REAL,
            $COL_BOOKING_DATE TEXT)"""

        db?.execSQL(createUsers)
        db?.execSQL(createRooms)
        db?.execSQL(createActivities)
        db?.execSQL(createBookings)
        insertMockData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_ROOMS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_ACTIVITIES")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKINGS")
        onCreate(db)
    }

    private fun insertMockData(db: SQLiteDatabase?) {
        db?.execSQL("INSERT INTO $TABLE_ROOMS ($COL_ROOM_TYPE, $COL_ROOM_DESC, $COL_ROOM_PRICE, $COL_ROOM_AVAIL) VALUES ('Mountain-View Cabin', 'Beautiful eco-friendly cabin with solar power.', 150.0, 1)")
        db?.execSQL("INSERT INTO $TABLE_ROOMS ($COL_ROOM_TYPE, $COL_ROOM_DESC, $COL_ROOM_PRICE, $COL_ROOM_AVAIL) VALUES ('Luxury Eco-Pod', 'Minimalist design with zero carbon footprint.', 99.0, 1)")
        db?.execSQL("INSERT INTO $TABLE_ROOMS ($COL_ROOM_TYPE, $COL_ROOM_DESC, $COL_ROOM_PRICE, $COL_ROOM_AVAIL) VALUES ('Forest Treehouse', 'Nestled deep in nature, sustainable materials.', 200.0, 1)")

        db?.execSQL("INSERT INTO $TABLE_ACTIVITIES ($COL_ACT_TITLE, $COL_ACT_DESC, $COL_ACT_DATE, $COL_ACT_PRICE) VALUES ('Guided Mountain Hike', 'Explore local trails with an expert guide.', '2026-06-01', 25.0)")
        db?.execSQL("INSERT INTO $TABLE_ACTIVITIES ($COL_ACT_TITLE, $COL_ACT_DESC, $COL_ACT_DATE, $COL_ACT_PRICE) VALUES ('Sustainability Workshop', 'Learn organic farming and eco practices.', '2026-06-02', 15.0)")
        db?.execSQL("INSERT INTO $TABLE_ACTIVITIES ($COL_ACT_TITLE, $COL_ACT_DESC, $COL_ACT_DATE, $COL_ACT_PRICE) VALUES ('Bird Watching Tour', 'Spot rare mountain birds with binoculars.', '2026-06-03', 20.0)")
        db?.execSQL("INSERT INTO $TABLE_ACTIVITIES ($COL_ACT_TITLE, $COL_ACT_DESC, $COL_ACT_DATE, $COL_ACT_PRICE) VALUES ('Eco River Kayaking', 'Paddle through scenic eco waterways.', '2026-06-04', 35.0)")
    }

    fun registerUser(name: String, email: String, password: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_NAME, name)
            put(COL_USER_EMAIL, email)
            put(COL_USER_PASSWORD, password)
        }
        val result = db.insert(TABLE_USERS, null, values)
        return result != -1L
    }

    fun checkUser(email: String, password: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE $COL_USER_EMAIL=? AND $COL_USER_PASSWORD=?",
            arrayOf(email, password)
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getUserName(email: String): String {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_USER_NAME FROM $TABLE_USERS WHERE $COL_USER_EMAIL=?",
            arrayOf(email)
        )
        var name = "Guest"
        if (cursor.moveToFirst()) name = cursor.getString(0)
        cursor.close()
        return name
    }

    fun getAllRooms(): ArrayList<Room> {
        val list = ArrayList<Room>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ROOMS", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(Room(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getDouble(3), cursor.getInt(4)))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getAllActivities(): ArrayList<ActivityItem> {
        val list = ArrayList<ActivityItem>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ACTIVITIES", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(ActivityItem(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getDouble(4)))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // Booking save කරන function
    fun addBooking(userEmail: String, type: String, name: String, price: Double, date: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_BOOKING_USER_EMAIL, userEmail)
            put(COL_BOOKING_TYPE, type)
            put(COL_BOOKING_NAME, name)
            put(COL_BOOKING_PRICE, price)
            put(COL_BOOKING_DATE, date)
        }
        val result = db.insert(TABLE_BOOKINGS, null, values)
        return result != -1L
    }

    // User ගේ bookings ගන්න function
    fun getUserBookings(userEmail: String): ArrayList<String> {
        val list = ArrayList<String>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_BOOKINGS WHERE $COL_BOOKING_USER_EMAIL=?",
            arrayOf(userEmail)
        )
        if (cursor.moveToFirst()) {
            do {
                val entry = "${cursor.getString(2)}: ${cursor.getString(3)} - $${cursor.getDouble(4)} (${cursor.getString(5)})"
                list.add(entry)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
    // Room book කරන function
    fun bookRoom(userEmail: String, roomType: String, price: Double, checkIn: String, checkOut: String): Boolean {
        val db = this.writableDatabase

        // Booking table එකට save කරනවා
        val values = ContentValues().apply {
            put(COL_BOOKING_USER_EMAIL, userEmail)
            put(COL_BOOKING_TYPE, "Room")
            put(COL_BOOKING_NAME, roomType)
            put(COL_BOOKING_PRICE, price)
            put(COL_BOOKING_DATE, "$checkIn to $checkOut")
        }
        val result = db.insert(TABLE_BOOKINGS, null, values)

        // Room availability update කරනවා
        if (result != -1L) {
            db.execSQL("UPDATE $TABLE_ROOMS SET $COL_ROOM_AVAIL = 0 WHERE $COL_ROOM_TYPE = '$roomType'")
        }
        return result != -1L
    }

    // Available rooms පමණක් ගන්න
    fun getAvailableRooms(): ArrayList<Room> {
        val list = ArrayList<Room>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ROOMS WHERE $COL_ROOM_AVAIL = 1",
            null
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(Room(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getInt(4)
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // Price range අනුව rooms filter කරන්න
    fun getRoomsByPrice(minPrice: Double, maxPrice: Double): ArrayList<Room> {
        val list = ArrayList<Room>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ROOMS WHERE $COL_ROOM_PRICE BETWEEN ? AND ? AND $COL_ROOM_AVAIL = 1",
            arrayOf(minPrice.toString(), maxPrice.toString())
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(Room(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getInt(4)
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}