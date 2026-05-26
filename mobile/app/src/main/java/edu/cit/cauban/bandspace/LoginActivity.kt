package edu.cit.cauban.bandspace

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import edu.cit.cauban.bandspace.api.RetrofitClient
import edu.cit.cauban.bandspace.model.AuthResponse
import edu.cit.cauban.bandspace.model.LoginRequest
import edu.cit.cauban.bandspace.util.SessionManager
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

class LoginActivity : AppCompatActivity() {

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
                Log.e("LoginActivity", "Google Sign In Failed", e)
            }
        } else {
            Toast.makeText(this, "Google Sign-In canceled or failed (Code: ${result.resultCode})", Toast.LENGTH_SHORT).show()
            Log.e("LoginActivity", "Result not OK: ${result.resultCode}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        sessionManager = SessionManager(this)

        val etEmail = findViewById<EditText>(R.id.etLoginEmail)
        val etPassword = findViewById<EditText>(R.id.etLoginPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvGoToRegister = findViewById<TextView>(R.id.tvGoToRegister)

        tvGoToRegister.setOnClickListener {
            // Adjust to your registration activity if different
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                val request = LoginRequest(email, password)

                RetrofitClient.instance.loginUser(request).enqueue(object : Callback<AuthResponse> {
                    override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                        if (response.isSuccessful && response.body() != null) {

                            // Get the flat user data directly from the response
                            val authData = response.body()!!

                            // Save to session
                            sessionManager.saveUserSession(
                                authData.id,
                                authData.firstName ?: "",
                                authData.lastName ?: "",
                                authData.bandName ?: "The Increments",
                                authData.email ?: "",
                                authData.profilePicture
                            )

                            Toast.makeText(this@LoginActivity, "Welcome, ${authData.firstName}!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                            finish()
                        } else {
                            // Show the specific error from the backend (e.g., "Please check your inbox...")
                            val errorBody = response.errorBody()?.string() ?: "Invalid email or password"
                            Toast.makeText(this@LoginActivity, errorBody, Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                        Toast.makeText(this@LoginActivity, "Server Connection Error", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }

        val btnGoogleLogin = findViewById<Button>(R.id.btnGoogleLogin)
        btnGoogleLogin.setOnClickListener {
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
                // Fetch the access token using GoogleAuthUtil
                val scopes = "oauth2:${Scopes.PROFILE} ${Scopes.EMAIL}"
                val accessToken = GoogleAuthUtil.getToken(this@LoginActivity, account.account!!, scopes)

                withContext(Dispatchers.Main) {
                    sendGoogleTokenToBackend(accessToken)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Failed to get Google Access Token: ${e.message}", Toast.LENGTH_LONG).show()
                    Log.e("LoginActivity", "Token Error", e)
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
                    Toast.makeText(this@LoginActivity, "Welcome, ${authData.firstName}!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, "Backend Google Auth Failed", Toast.LENGTH_SHORT).show()
                    Log.e("LoginActivity", "Backend Google Auth Failed: ${response.code()} ${response.message()}")
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                Toast.makeText(this@LoginActivity, "Server Connection Error", Toast.LENGTH_SHORT).show()
                Log.e("LoginActivity", "Server Connection Error", t)
            }
        })
    }
}