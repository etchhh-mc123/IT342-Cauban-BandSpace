package edu.cit.cauban.bandspace

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import edu.cit.cauban.bandspace.api.RetrofitClient
import edu.cit.cauban.bandspace.model.*
import edu.cit.cauban.bandspace.util.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale

class BookingActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)
        setContentView(R.layout.activity_booking)

        val studioId = intent.getLongExtra("STUDIO_ID", -1)
        val studioName = intent.getStringExtra("STUDIO_NAME") ?: "Studio"

        findViewById<TextView>(R.id.tvTargetStudio).text = studioName

        val etDate = findViewById<EditText>(R.id.etBookingDate)
        val etTime = findViewById<EditText>(R.id.etStartTime)
        val etDuration = findViewById<EditText>(R.id.etDuration)
        val btnConfirm = findViewById<Button>(R.id.btnConfirmBooking)
        
        val btnViewAvailability = findViewById<Button>(R.id.btnViewAvailability)
        val cvSummary = findViewById<android.view.View>(R.id.cvSummary)
        val tvBookingSummary = findViewById<TextView>(R.id.tvBookingSummary)
        val studioPrice = intent.getDoubleExtra("STUDIO_PRICE", 0.0)

        fun updateSummary() {
            val date = etDate.text.toString()
            val time = etTime.text.toString()
            val durationStr = etDuration.text.toString()
            
            if (date.isNotEmpty() && time.isNotEmpty() && durationStr.isNotEmpty()) {
                val duration = durationStr.toIntOrNull() ?: 1
                val total = duration * studioPrice
                tvBookingSummary.text = "\uD83D\uDCCB Summary: $studioName · $date · $time · ${duration}h · ₱${total.toInt()}"
                cvSummary.visibility = android.view.View.VISIBLE
            } else {
                cvSummary.visibility = android.view.View.GONE
            }
        }

        val watcher = object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) { updateSummary() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }
        
        etDate.addTextChangedListener(watcher)
        etTime.addTextChangedListener(watcher)
        etDuration.addTextChangedListener(watcher)

        btnViewAvailability.setOnClickListener {
            fetchAndShowAvailability(studioId)
        }

        etDate.setOnClickListener {
            val cal = Calendar.getInstance()
            val dp = DatePickerDialog(this, R.style.MaroonTimePickerTheme, { _, y, m, d ->
                etDate.setText(String.format("%d-%02d-%02d", y, m + 1, d))
                updateSummary()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
            dp.setButton(DialogInterface.BUTTON_POSITIVE, "Ok", dp)
            dp.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel", dp)
            dp.show()
            dp.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.parseColor("#800000"))
        }

        etTime.setOnClickListener {
            val cal = Calendar.getInstance()
            val tp = TimePickerDialog(this, R.style.MaroonTimePickerTheme, { _, h, m ->
                etTime.setText(String.format("%02d:%02d", h, m))
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false)
            tp.setButton(DialogInterface.BUTTON_POSITIVE, "Ok", tp)
            tp.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel", tp)
            tp.show()
            tp.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.parseColor("#800000"))
        }

        btnConfirm.setOnClickListener {
            val date = etDate.text.toString()
            val time = etTime.text.toString()
            val duration = etDuration.text.toString().toIntOrNull() ?: 1

            if (date.isNotEmpty() && time.isNotEmpty()) {
                val bookingRequest = Booking(
                    user = User(id = sessionManager.getUserId()),
                    room = Studio(id = studioId, name = "", type = "", pricePerHour = 0.0, capacity = 0, description = "", equipmentList = "", status = ""),
                    bookingDate = date,
                    startTime = time,
                    durationHours = duration
                )

                RetrofitClient.instance.createBooking(bookingRequest).enqueue(object : Callback<Booking> {
                    override fun onResponse(call: Call<Booking>, response: Response<Booking>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@BookingActivity, "Booking Successful!", Toast.LENGTH_LONG).show()
                            finish()
                        } else {
                            Toast.makeText(this@BookingActivity, "Booking Failed: Slot Taken", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onFailure(call: Call<Booking>, t: Throwable) {
                        Toast.makeText(this@BookingActivity, "Connection Error", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }
    }

    private fun fetchAndShowAvailability(studioId: Long) {
        RetrofitClient.instance.getBookingsByRoom(studioId).enqueue(object : Callback<List<Booking>> {
            override fun onResponse(call: Call<List<Booking>>, response: Response<List<Booking>>) {
                if (response.isSuccessful) {
                    val allBookings = response.body() ?: emptyList()
                    val activeBookings = allBookings.filter { it.status == "PENDING" || it.status == "CONFIRMED" }
                        .sortedBy { it.bookingDate }
                    
                    val dialogView = layoutInflater.inflate(R.layout.dialog_availability_calendar, null)
                    
                    val tvMonthYear = dialogView.findViewById<TextView>(R.id.tvMonthYear)
                    val tvSelectedDateHeader = dialogView.findViewById<TextView>(R.id.tvSelectedDateHeader)
                    val btnPrevMonth = dialogView.findViewById<android.widget.ImageButton>(R.id.btnPrevMonth)
                    val btnNextMonth = dialogView.findViewById<android.widget.ImageButton>(R.id.btnNextMonth)
                    val btnCloseCalendar = dialogView.findViewById<Button>(R.id.btnCloseCalendar)
                    
                    val rvCalendar = dialogView.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvCalendar)
                    val rvHourSchedule = dialogView.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvHourSchedule)
                    
                    rvCalendar.layoutManager = androidx.recyclerview.widget.GridLayoutManager(this@BookingActivity, 7)
                    rvHourSchedule.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@BookingActivity)

                    var currentCal = Calendar.getInstance()
                    
                    fun updateHourSchedule(selectedYear: Int, selectedMonth: Int, selectedDay: Int) {
                        val dateStr = String.format("%d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
                        tvSelectedDateHeader.text = String.format("%02d/%02d/%d", selectedMonth + 1, selectedDay, selectedYear)
                        
                        val bookingsOnDate = activeBookings.filter { it.bookingDate == dateStr }
                        
                        val slots = mutableListOf<HourSlot>()
                        val sdf24 = SimpleDateFormat("HH:mm", Locale.getDefault())
                        val sdf12 = SimpleDateFormat("hh:mm a", Locale.getDefault())
                        
                        for (hour in 7..23) {
                            val timeStr = String.format("%02d:00", hour)
                            val displayTime = sdf12.format(sdf24.parse(timeStr)!!)
                            
                            // Check if this hour is booked
                            val booking = bookingsOnDate.find { b ->
                                try {
                                    val bTimeStr = if (b.startTime.length > 5) b.startTime.substring(0, 5) else b.startTime
                                    val bStartHour = bTimeStr.split(":")[0].toInt()
                                    val bEndHour = bStartHour + b.durationHours
                                    hour in bStartHour until bEndHour
                                } catch (e: Exception) { false }
                            }
                            
                            // If this hour is the start of a booking, or it's free, add it.
                            // If it's in the middle of a booking, we don't add a new slot because the first slot expands!
                            if (booking == null) {
                                slots.add(HourSlot(hour, displayTime, null))
                            } else {
                                val bStartHour = (if (booking.startTime.length > 5) booking.startTime.substring(0, 5) else booking.startTime).split(":")[0].toInt()
                                if (hour == bStartHour) {
                                    slots.add(HourSlot(hour, displayTime, booking))
                                }
                            }
                        }
                        rvHourSchedule.adapter = HourAdapter(slots)
                    }

                    fun renderCalendar() {
                        val year = currentCal.get(Calendar.YEAR)
                        val month = currentCal.get(Calendar.MONTH)
                        tvMonthYear.text = java.text.SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(currentCal.time)
                        
                        val cal = currentCal.clone() as Calendar
                        cal.set(Calendar.DAY_OF_MONTH, 1)
                        val startDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0 for Sunday
                        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                        
                        val days = mutableListOf<Int>()
                        for (i in 0 until startDayOfWeek) days.add(0)
                        for (i in 1..maxDays) days.add(i)
                        
                        // Extract booked days for this month
                        val bookedDays = mutableSetOf<Int>()
                        val monthPrefix = String.format("%d-%02d-", year, month + 1)
                        activeBookings.forEach {
                            if (it.bookingDate.startsWith(monthPrefix)) {
                                try {
                                    bookedDays.add(it.bookingDate.substring(8, 10).toInt())
                                } catch (e: Exception) {}
                            }
                        }
                        
                        val calendarAdapter = CalendarAdapter(days, bookedDays, month, year) { selectedDay ->
                            updateHourSchedule(year, month, selectedDay)
                        }
                        rvCalendar.adapter = calendarAdapter
                    }

                    btnPrevMonth.setOnClickListener {
                        currentCal.add(Calendar.MONTH, -1)
                        renderCalendar()
                    }
                    
                    btnNextMonth.setOnClickListener {
                        currentCal.add(Calendar.MONTH, 1)
                        renderCalendar()
                    }

                    renderCalendar()
                    val today = Calendar.getInstance()
                    if (currentCal.get(Calendar.MONTH) == today.get(Calendar.MONTH)) {
                        updateHourSchedule(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH))
                    } else {
                        updateHourSchedule(currentCal.get(Calendar.YEAR), currentCal.get(Calendar.MONTH), 1)
                        (rvCalendar.adapter as? CalendarAdapter)?.setSelectedDay(1)
                    }

                    val dialog = android.app.AlertDialog.Builder(this@BookingActivity, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
                        .setView(dialogView)
                        .create()

                    btnCloseCalendar.setOnClickListener { dialog.dismiss() }
                    dialog.show()
                } else {
                    Toast.makeText(this@BookingActivity, "Failed to load availability", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<List<Booking>>, t: Throwable) {
                Toast.makeText(this@BookingActivity, "Connection error", Toast.LENGTH_SHORT).show()
            }
        })
    }
}