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
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.common.Scopes
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.activity.result.contract.ActivityResultContracts
import android.util.Log
import edu.cit.cauban.bandspace.util.SessionManager

class HomeActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    private val googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                if (account != null && account.account != null) {
                    fetchGoogleAccessTokenAndLogin(account)
                }
            } catch (e: ApiException) {
                Toast.makeText(this, "Google Sign-In failed: ${e.statusCode}", Toast.LENGTH_SHORT).show()
                Log.e("HomeActivity", "Google Sign In Failed", e)
            }
        } else {
            Toast.makeText(this, "Google Sign-In canceled or failed (Code: ${result.resultCode})", Toast.LENGTH_SHORT).show()
            Log.e("HomeActivity", "Result not OK: ${result.resultCode}")
        }
    }
//damn
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        sessionManager = SessionManager(this)

        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val fName = findViewById<EditText>(R.id.etFirstName).text.toString().trim()
            val lName = findViewById<EditText>(R.id.etLastName).text.toString().trim()
            val bName = findViewById<EditText>(R.id.etBandName).text.toString().trim()
            val email = findViewById<EditText>(R.id.etEmail).text.toString().trim()
            val pass = findViewById<EditText>(R.id.etPassword).text.toString().trim()
            val confirmPass = findViewById<EditText>(R.id.etConfirmPassword).text.toString().trim()

            if (fName.isEmpty() || lName.isEmpty() || email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this@HomeActivity, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            } else if (pass != confirmPass) {
                Toast.makeText(this@HomeActivity, "Passwords do not match. Please try again.", Toast.LENGTH_SHORT).show()
            } else {
                val request = RegisterRequest(fName, lName, bName, email, pass)

                RetrofitClient.instance.registerUser(request).enqueue(object : Callback<okhttp3.ResponseBody> {
                    override fun onResponse(call: Call<okhttp3.ResponseBody>, response: Response<okhttp3.ResponseBody>) {
                        if (response.isSuccessful) {
                            Toast.makeText(
                                this@HomeActivity,
                                "✅ Account created! Please check your email inbox to verify your account before logging in.",
                                Toast.LENGTH_LONG
                            ).show()
                            startActivity(Intent(this@HomeActivity, LoginActivity::class.java))
                            finish()
                        } else {
                            // Reads the specific error message (e.g., "Email already taken")
                            val errorBody = response.errorBody()?.string() ?: "Unknown Server Error"
                            Toast.makeText(this@HomeActivity, errorBody, Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<okhttp3.ResponseBody>, t: Throwable) {
                        Toast.makeText(this@HomeActivity, "Connection Failed: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }

        val btnGoogleRegister = findViewById<Button>(R.id.btnGoogleRegister)
        btnGoogleRegister.setOnClickListener {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestProfile()
                .requestScopes(Scope(Scopes.PROFILE), Scope(Scopes.EMAIL))
                .build()

            val googleSignInClient = GoogleSignIn.getClient(this, gso)
            // Sign out to ensure we can choose account again if needed
            googleSignInClient.signOut().addOnCompleteListener {
                googleSignInLauncher.launch(googleSignInClient.signInIntent)
            }
        }
    }

    private fun fetchGoogleAccessTokenAndLogin(account: GoogleSignInAccount) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val scopes = "oauth2:${Scopes.PROFILE} ${Scopes.EMAIL}"
                val accessToken = GoogleAuthUtil.getToken(this@HomeActivity, account.account!!, scopes)

                withContext(Dispatchers.Main) {
                    sendGoogleTokenToBackend(accessToken)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@HomeActivity, "Failed to get Google Access Token: ${e.message}", Toast.LENGTH_LONG).show()
                    Log.e("HomeActivity", "Token Error", e)
                }
            }
        }
    }

    private fun sendGoogleTokenToBackend(accessToken: String) {
        val request = mapOf("token" to accessToken)
        RetrofitClient.instance.googleLogin(request).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val authData = response.body()!!
                    sessionManager.saveUserSession(
                        authData.id,
                        authData.firstName ?: "",
                        authData.lastName ?: "",
                        authData.bandName ?: "The Increments",
                        authData.email ?: "",
                        authData.profilePicture
                    )
                    Toast.makeText(this@HomeActivity, "Welcome, ${authData.firstName}!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@HomeActivity, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this@HomeActivity, "Backend Google Auth Failed", Toast.LENGTH_SHORT).show()
                    Log.e("HomeActivity", "Backend Google Auth Failed: ${response.code()} ${response.message()}")
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                Toast.makeText(this@HomeActivity, "Server Connection Error", Toast.LENGTH_SHORT).show()
                Log.e("HomeActivity", "Server Connection Error", t)
            }
        })
    }
}