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

        etDate.setOnClickListener {
            val cal = Calendar.getInstance()
            val dp = DatePickerDialog(this, R.style.MaroonTimePickerTheme, { _, y, m, d ->
                etDate.setText(String.format("%d-%02d-%02d", y, m + 1, d))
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
                // FIXED: Using real session ID instead of hardcoded 1L[cite: 7]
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
}