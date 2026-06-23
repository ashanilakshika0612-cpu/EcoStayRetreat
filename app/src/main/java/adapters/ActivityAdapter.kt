package com.example.ecostayretreat.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.ecostayretreat.R
import com.example.ecostayretreat.database.DatabaseHelper
import com.example.ecostayretreat.models.ActivityItem

class ActivityAdapter(
    private val actList: ArrayList<ActivityItem>,
    private val userEmail: String  // ← user email pass
) : RecyclerView.Adapter<ActivityAdapter.ActViewHolder>() {

    class ActViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvActTitle)
        val desc: TextView = view.findViewById(R.id.tvActDesc)
        val date: TextView = view.findViewById(R.id.tvActDate)
        val price: TextView = view.findViewById(R.id.tvActPrice)
        val reserveBtn: Button = view.findViewById(R.id.btnReserveAct)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity, parent, false)
        return ActViewHolder(view)
    }

    override fun onBindViewHolder(holder: ActViewHolder, position: Int) {
        val act = actList[position]
        holder.title.text = act.title
        holder.desc.text = act.description
        holder.date.text = "Date: ${act.date}"
        holder.price.text = "Price: $${act.price}"

        holder.reserveBtn.setOnClickListener {
            val dbHelper = DatabaseHelper(holder.itemView.context)

            // Database save
            val success = dbHelper.addBooking(
                userEmail,
                "Activity",
                act.title,
                act.price,
                act.date
            )

            if (success) {
                Toast.makeText(
                    holder.itemView.context,
                    "Reserved!\n${act.title}\nDate: ${act.date}\nPrice: $${act.price}",
                    Toast.LENGTH_LONG
                ).show()
                holder.reserveBtn.text = "Reserved"
                holder.reserveBtn.isEnabled = false
            } else {
                Toast.makeText(
                    holder.itemView.context,
                    "Reservation failed. Try again!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun getItemCount(): Int = actList.size
}