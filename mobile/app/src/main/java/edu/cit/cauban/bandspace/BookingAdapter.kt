package edu.cit.cauban.bandspace

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import edu.cit.cauban.bandspace.model.Booking

class BookingAdapter(private val bookings: List<Booking>) : RecyclerView.Adapter<BookingAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // These IDs must exist in item_booking_card.xml
        val tvStudioName: TextView = view.findViewById(R.id.tvBookedStudioName)
        val tvDate: TextView = view.findViewById(R.id.tvBookingDate)
        val tvTime: TextView = view.findViewById(R.id.tvBookingTime)
        val tvStatus: TextView = view.findViewById(R.id.tvBookingStatus)
        val cvStatus: MaterialCardView = view.findViewById(R.id.cvBookingStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking_card, parent, false)
        return ViewHolder(view)
    }

    private fun formatTime(timeStr: String): String {
        val parts = timeStr.split(":")
        if (parts.size < 2) return timeStr
        var h = parts[0].toIntOrNull() ?: return timeStr
        val m = parts[1]
        val suffix = if (h >= 12) "PM" else "AM"
        if (h > 12) h -= 12
        if (h == 0) h = 12
        return "$h:$m $suffix"
    }

    private fun computeEndTime(timeStr: String, durationHours: Int): String {
        val parts = timeStr.split(":")
        if (parts.size < 2) return timeStr
        var h = (parts[0].toIntOrNull() ?: return timeStr) + durationHours
        val m = parts[1]
        val suffix = if (h in 12..23) "PM" else "AM"
        h %= 24
        if (h > 12) h -= 12
        if (h == 0) h = 12
        return "$h:$m $suffix"
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val booking = bookings[position]

        holder.tvStudioName.text = booking.room.name
        holder.tvDate.text = booking.bookingDate
        
        val start12h = formatTime(booking.startTime)
        val end12h = computeEndTime(booking.startTime, booking.durationHours)
        holder.tvTime.text = "$start12h - $end12h (${booking.durationHours} hr/s)"
        
        holder.tvStatus.text = booking.status

        // Status color coding[cite: 6]
        val context = holder.itemView.context
        when (booking.status) {
            "CONFIRMED" -> {
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_confirmed))
                holder.cvStatus.setCardBackgroundColor(Color.parseColor("#1A4ADE80"))
                holder.cvStatus.strokeColor = ContextCompat.getColor(context, R.color.status_confirmed)
            }
            "PENDING" -> {
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending))
                holder.cvStatus.setCardBackgroundColor(Color.parseColor("#1AFBBF24"))
                holder.cvStatus.strokeColor = ContextCompat.getColor(context, R.color.status_pending)
            }
            "DECLINED", "CANCELLED" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#F87171")) // Red
                holder.cvStatus.setCardBackgroundColor(Color.parseColor("#1AF87171"))
                holder.cvStatus.strokeColor = Color.parseColor("#F87171")
            }
            else -> {
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                holder.cvStatus.setCardBackgroundColor(Color.parseColor("#1AFFFFFF"))
                holder.cvStatus.strokeColor = ContextCompat.getColor(context, R.color.text_muted)
            }
        }
    }

    override fun getItemCount() = bookings.size
}