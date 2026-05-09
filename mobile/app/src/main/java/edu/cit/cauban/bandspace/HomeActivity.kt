package edu.cit.cauban.bandspace

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import edu.cit.cauban.bandspace.api.RetrofitClient
import edu.cit.cauban.bandspace.model.AuthResponse
import edu.cit.cauban.bandspace.model.RegisterRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val fName = findViewById<EditText>(R.id.etFirstName).text.toString().trim()
            val lName = findViewById<EditText>(R.id.etLastName).text.toString().trim()
            val bName = findViewById<EditText>(R.id.etBandName).text.toString().trim()
            val email = findViewById<EditText>(R.id.etEmail).text.toString().trim()
            val pass = findViewById<EditText>(R.id.etPassword).text.toString().trim()

            if (fName.isEmpty() || lName.isEmpty() || bName.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this@HomeActivity, "Please fill all five fields", Toast.LENGTH_SHORT).show()
            } else {
                val request = RegisterRequest(fName, lName, bName, email, pass)

                RetrofitClient.instance.registerUser(request).enqueue(object : Callback<AuthResponse> {
                    override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@HomeActivity, "Registration Successful!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@HomeActivity, LoginActivity::class.java))
                            finish()
                        } else {
                            // Reads the specific error message (e.g., "Email already taken")
                            val errorBody = response.errorBody()?.string() ?: "Unknown Server Error"
                            Toast.makeText(this@HomeActivity, errorBody, Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                        Toast.makeText(this@HomeActivity, "Connection Failed: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }
    }
}