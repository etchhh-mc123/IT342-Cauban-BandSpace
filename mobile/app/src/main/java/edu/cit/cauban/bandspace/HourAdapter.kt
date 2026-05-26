package edu.cit.cauban.bandspace

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import edu.cit.cauban.bandspace.model.Booking
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class HourSlot(
    val hourOfDay: Int,
    val timeLabel: String,
    val booking: Booking? = null
)

class HourAdapter(
    private val slots: List<HourSlot>
) : RecyclerView.Adapter<HourAdapter.HourViewHolder>() {

    class HourViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvHourLabel: TextView = view.findViewById(R.id.tvHourLabel)
        val tvAvailable: TextView = view.findViewById(R.id.tvAvailable)
        val cvBookedBlock: View = view.findViewById(R.id.cvBookedBlock)
        val tvBookingTimeRange: TextView = view.findViewById(R.id.tvBookingTimeRange)
        val tvBookingStatus: TextView = view.findViewById(R.id.tvBookingStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_hour_slot, parent, false)
        return HourViewHolder(view)
    }

    override fun onBindViewHolder(holder: HourViewHolder, position: Int) {
        val slot = slots[position]
        holder.tvHourLabel.text = slot.timeLabel

        if (slot.booking != null) {
            holder.tvAvailable.visibility = View.GONE
            holder.cvBookedBlock.visibility = View.VISIBLE
            
            // Format time range based on duration
            val timeRange = formatTimeRange(slot.booking.startTime, slot.booking.durationHours)
            holder.tvBookingTimeRange.text = timeRange
            holder.tvBookingStatus.text = "(${slot.booking.status} - ${slot.booking.durationHours}h)"
            
            // Adjust height based on duration for a cooler block effect
            val heightDp = 48 * slot.booking.durationHours
            val scale = holder.itemView.context.resources.displayMetrics.density
            val pixels = (heightDp * scale + 0.5f).toInt()
            holder.cvBookedBlock.layoutParams.height = pixels
            holder.cvBookedBlock.requestLayout()
        } else {
            holder.tvAvailable.visibility = View.VISIBLE
            holder.cvBookedBlock.visibility = View.GONE
            
            // Reset to default height
            holder.cvBookedBlock.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        }
    }

    override fun getItemCount() = slots.size
    
    private fun formatTimeRange(startTimeStr: String, durationHrs: Int): String {
        return try {
            val sdf24 = SimpleDateFormat("HH:mm", Locale.getDefault())
            val sdf12 = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val timeStr = if (startTimeStr.length > 5) startTimeStr.substring(0, 5) else startTimeStr
            val startDate = sdf24.parse(timeStr) ?: return startTimeStr
            
            val startFormatted = sdf12.format(startDate)
            val calEnd = Calendar.getInstance()
            calEnd.time = startDate
            calEnd.add(Calendar.HOUR_OF_DAY, durationHrs)
            val endFormatted = sdf12.format(calEnd.time)
            
            "$startFormatted - $endFormatted"
        } catch (e: Exception) {
            startTimeStr
        }
    }
}
