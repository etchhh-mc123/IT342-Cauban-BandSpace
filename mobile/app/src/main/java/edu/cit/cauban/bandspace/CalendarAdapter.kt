package edu.cit.cauban.bandspace

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

class CalendarAdapter(
    private val days: List<Int>,
    private val bookedDates: Set<Int>, // Which days have bookings
    private val currentMonth: Int,
    private val currentYear: Int,
    private val onDateSelected: (Int) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder>() {

    private var selectedDay = Calendar.getInstance().let {
        if (it.get(Calendar.MONTH) == currentMonth && it.get(Calendar.YEAR) == currentYear)
            it.get(Calendar.DAY_OF_MONTH)
        else -1
    }

    class CalendarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDayNumber: TextView = view.findViewById(R.id.tvDayNumber)
        val vEventDot: View = view.findViewById(R.id.vEventDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_calendar_day, parent, false)
        return CalendarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarViewHolder, position: Int) {
        val day = days[position]
        
        if (day == 0) {
            holder.tvDayNumber.text = ""
            holder.vEventDot.visibility = View.INVISIBLE
            holder.itemView.setOnClickListener(null)
            holder.tvDayNumber.background = null
            return
        }

        holder.tvDayNumber.text = day.toString()

        // Highlight selected day
        if (day == selectedDay) {
            val bg = GradientDrawable()
            bg.shape = GradientDrawable.OVAL
            bg.setColor(Color.parseColor("#44800000")) // faint red highlight
            holder.tvDayNumber.background = bg
            holder.tvDayNumber.setTextColor(Color.WHITE)
        } else {
            holder.tvDayNumber.background = null
            holder.tvDayNumber.setTextColor(Color.parseColor("#E0E0E0"))
        }

        // Show red dot if this day has any bookings
        if (bookedDates.contains(day)) {
            holder.vEventDot.visibility = View.VISIBLE
        } else {
            holder.vEventDot.visibility = View.INVISIBLE
        }

        holder.itemView.setOnClickListener {
            val oldSelected = selectedDay
            selectedDay = day
            // Only notify changed positions to avoid flickering
            val oldPos = days.indexOf(oldSelected)
            if (oldPos != -1) notifyItemChanged(oldPos)
            notifyItemChanged(position)
            
            onDateSelected(day)
        }
    }

    override fun getItemCount() = days.size
    
    fun setSelectedDay(day: Int) {
        val oldSelected = selectedDay
        selectedDay = day
        val oldPos = days.indexOf(oldSelected)
        val newPos = days.indexOf(day)
        if (oldPos != -1) notifyItemChanged(oldPos)
        if (newPos != -1) notifyItemChanged(newPos)
    }
}
