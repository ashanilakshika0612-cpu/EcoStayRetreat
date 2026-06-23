package com.example.ecostayretreat.adapters

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.ecostayretreat.R
import com.example.ecostayretreat.database.DatabaseHelper
import com.example.ecostayretreat.models.Room
import java.util.Calendar

class RoomAdapter(
    private val roomList: ArrayList<Room>,
    private val userEmail: String  // ← user email pass කරනවා
) : RecyclerView.Adapter<RoomAdapter.RoomViewHolder>() {

    class RoomViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val type: TextView = view.findViewById(R.id.tvRoomType)
        val desc: TextView = view.findViewById(R.id.tvRoomDesc)
        val price: TextView = view.findViewById(R.id.tvRoomPrice)
        val availability: TextView = view.findViewById(R.id.tvRoomAvail)
        val bookBtn: Button = view.findViewById(R.id.btnBookRoomClick)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_room, parent, false)
        return RoomViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = roomList[position]
        holder.type.text = room.type
        holder.desc.text = room.description
        holder.price.text = "$${room.price} / Night"
        holder.availability.text = if (room.isAvailable == 1) "Available" else "Not Available"
        holder.availability.setTextColor(
            if (room.isAvailable == 1)
                holder.itemView.context.getColor(android.R.color.holo_green_dark)
            else
                holder.itemView.context.getColor(android.R.color.holo_red_dark)
        )

        // Room available නැත්නම් button disable කරනවා
        if (room.isAvailable == 0) {
            holder.bookBtn.isEnabled = false
            holder.bookBtn.text = "Not Available"
            return
        }

        holder.bookBtn.setOnClickListener {
            showDatePicker(holder.itemView.context, room)
        }
    }

    private fun showDatePicker(context: Context, room: Room) {
        val calendar = Calendar.getInstance()

        // Check-in date picker
        DatePickerDialog(context, { _, checkInYear, checkInMonth, checkInDay ->
            val checkIn = "$checkInYear-${checkInMonth + 1}-$checkInDay"

            // Check-out date picker
            DatePickerDialog(context, { _, checkOutYear, checkOutMonth, checkOutDay ->
                val checkOut = "$checkOutYear-${checkOutMonth + 1}-$checkOutDay"

                // Validation — check-out date check-in date ට පසු විය යුතුයි
                if (checkOutYear < checkInYear ||
                    (checkOutYear == checkInYear && checkOutMonth < checkInMonth) ||
                    (checkOutYear == checkInYear && checkOutMonth == checkInMonth && checkOutDay <= checkInDay)) {
                    Toast.makeText(context, "Check-out date must be after Check-in date!", Toast.LENGTH_SHORT).show()
                    return@DatePickerDialog
                }

                // Database එකට save කරනවා
                val dbHelper = DatabaseHelper(context)
                val success = dbHelper.bookRoom(userEmail, room.type, room.price, checkIn, checkOut)

                if (success) {
                    Toast.makeText(context,
                        "Room Booked!\n${room.type}\nCheck-in: $checkIn\nCheck-out: $checkOut",
                        Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Booking failed. Try again!", Toast.LENGTH_SHORT).show()
                }

            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun getItemCount(): Int = roomList.size
}