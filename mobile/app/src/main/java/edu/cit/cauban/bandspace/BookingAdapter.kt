package edu.cit.cauban.bandspace

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import edu.cit.cauban.bandspace.model.Booking // This import is required

class BookingAdapter(private val bookings: List<Booking>) : RecyclerView.Adapter<BookingAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // These IDs must exist in item_booking_card.xml
        val tvStudioName: TextView = view.findViewById(R.id.tvBookedStudioName)
        val tvDate: TextView = view.findViewById(R.id.tvBookingDate)
        val tvTime: TextView = view.findViewById(R.id.tvBookingTime)
        val tvStatus: TextView = view.findViewById(R.id.tvBookingStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val booking = bookings[position]

        holder.tvStudioName.text = booking.room.name
        holder.tvDate.text = booking.bookingDate
        holder.tvTime.text = "${booking.startTime} (${booking.durationHours} hr/s)"
        holder.tvStatus.text = booking.status

        // Status color coding[cite: 6]
        if (booking.status == "CONFIRMED") {
            holder.tvStatus.setTextColor(Color.parseColor("#2E7D32")) // Green
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#800000")) // Maroon
        }
    }

    override fun getItemCount() = bookings.size
}