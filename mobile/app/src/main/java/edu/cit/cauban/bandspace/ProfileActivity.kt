package edu.cit.cauban.bandspace

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import edu.cit.cauban.bandspace.api.RetrofitClient
import edu.cit.cauban.bandspace.model.User
import edu.cit.cauban.bandspace.util.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class ProfileActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private var ivProfile: ImageView? = null

    private val pickImageContract = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            ivProfile?.let { imageView ->
                Glide.with(this)
                    .load(it)
                    .circleCrop()
                    .into(imageView)
            }
            Toast.makeText(this, "Uploading new photo...", Toast.LENGTH_SHORT).show()
            uploadImageToBackend(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        sessionManager = SessionManager(this)

        ivProfile = findViewById(R.id.ivProfileLarge)
        val etBandName = findViewById<TextInputEditText>(R.id.etBandName)
        val etFirstName = findViewById<TextInputEditText>(R.id.etFirstName)
        val etLastName = findViewById<TextInputEditText>(R.id.etLastName)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val btnChangePhoto = findViewById<Button>(R.id.btnChangePhoto)
        val btnSaveProfile = findViewById<Button>(R.id.btnSaveProfile)

        // Verification banner views
        val cardVerifyBanner = findViewById<LinearLayout>(R.id.cardVerifyBanner)
        val tvVerifyIcon = findViewById<TextView>(R.id.tvVerifyIcon)
        val tvVerifyTitle = findViewById<TextView>(R.id.tvVerifyTitle)
        val tvVerifySub = findViewById<TextView>(R.id.tvVerifySub)
        val btnSendVerification = findViewById<MaterialButton>(R.id.btnSendVerification)

        etBandName?.setText(sessionManager.getBandName())
        etFirstName?.setText(sessionManager.getFirstName())
        etLastName?.setText(sessionManager.getLastName())
        etEmail?.setText(sessionManager.getEmail())

        // Fetch fresh user data from backend to get latest verified status
        val userId = sessionManager.getUserId()
        RetrofitClient.instance.getUserById(userId).enqueue(object : Callback<User> {
            override fun onResponse(call: Call<User>, response: Response<User>) {
                if (response.isSuccessful && response.body() != null) {
                    val freshUser = response.body()!!
                    val isVerified = freshUser.verified == true

                    if (isVerified) {
                        // Show green "Account Verified" state
                        cardVerifyBanner.setBackgroundResource(R.drawable.bg_verified_banner)
                        tvVerifyIcon.text = "✅"
                        tvVerifyTitle.text = "Account Verified"
                        tvVerifyTitle.setTextColor(0xFF00C864.toInt())
                        tvVerifySub.text = "Your email address has been confirmed."
                        btnSendVerification.visibility = View.GONE
                    } else {
                        // Show orange "Not Verified" state — already set via XML drawable
                        btnSendVerification.visibility = View.VISIBLE
                    }
                }
            }
            override fun onFailure(call: Call<User>, t: Throwable) {
                // Silently fail — user just keeps seeing cached data
            }
        })

        // Send Verification Email button
        btnSendVerification?.setOnClickListener {
            btnSendVerification.isEnabled = false
            btnSendVerification.text = "⏳  Sending..."
            val body = mapOf("userId" to userId)
            RetrofitClient.instance.resendVerification(body).enqueue(object : Callback<okhttp3.ResponseBody> {
                override fun onResponse(call: Call<okhttp3.ResponseBody>, response: Response<okhttp3.ResponseBody>) {
                    if (response.isSuccessful) {
                        btnSendVerification.text = "✅  Email Sent! Check your inbox"
                        Toast.makeText(
                            this@ProfileActivity,
                            "Verification email sent to ${sessionManager.getEmail()}",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        btnSendVerification.isEnabled = true
                        btnSendVerification.text = "📧  Send Verification Email"
                        Toast.makeText(this@ProfileActivity, "Failed to send email.", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<okhttp3.ResponseBody>, t: Throwable) {
                    btnSendVerification.isEnabled = true
                    btnSendVerification.text = "📧  Send Verification Email"
                    Toast.makeText(this@ProfileActivity, "Network error.", Toast.LENGTH_SHORT).show()
                }
            })
        }

        // Smart URL checking for current profile picture
        val rawProfilePic = sessionManager.getProfilePic()
        val displayUrl = if (rawProfilePic != null && rawProfilePic.startsWith("http")) {
            rawProfilePic
        } else if (rawProfilePic != null && rawProfilePic.isNotBlank()) {
            RetrofitClient.UPLOAD_URL + rawProfilePic.removePrefix("/").removePrefix("uploads/")
        } else {
            null
        }

        ivProfile?.let { imageView ->
            Glide.with(this)
                .load(displayUrl)
                .placeholder(R.drawable.ic_user_placeholder)
                .circleCrop()
                .into(imageView)
        }

        btnChangePhoto?.setOnClickListener {
            pickImageContract.launch("image/*")
        }

        btnSaveProfile?.setOnClickListener {
            val updatedUser = User(
                id = sessionManager.getUserId(),
                firstName = etFirstName?.text.toString().trim(),
                lastName = etLastName?.text.toString().trim(),
                bandName = etBandName?.text.toString().trim(),
                email = sessionManager.getEmail(),
                profilePicture = sessionManager.getProfilePic()
            )

            RetrofitClient.instance.updateUser(sessionManager.getUserId(), updatedUser)
                .enqueue(object : Callback<User> {
                    override fun onResponse(call: Call<User>, response: Response<User>) {
                        if (response.isSuccessful && response.body() != null) {
                            sessionManager.saveUserSession(
                                sessionManager.getUserId(),
                                updatedUser.firstName ?: "",
                                updatedUser.lastName ?: "",
                                updatedUser.bandName ?: "",
                                sessionManager.getEmail() ?: "",
                                updatedUser.profilePicture
                            )
                            Toast.makeText(this@ProfileActivity, "Profile Saved!", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@ProfileActivity, "Failed to save profile", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<User>, t: Throwable) {
                        Toast.makeText(this@ProfileActivity, "Network Error", Toast.LENGTH_SHORT).show()
                    }
                })
        }

        findViewById<android.view.View>(R.id.tvTitle)?.setOnClickListener { finish() }
    }

    private fun uploadImageToBackend(imageUri: Uri) {
        val file = getFileFromUri(imageUri) ?: return
        val requestFile = okhttp3.RequestBody.create(okhttp3.MediaType.parse("image/*"), file)
        val body = okhttp3.MultipartBody.Part.createFormData("file", file.name, requestFile)
        val userId = sessionManager.getUserId()

        RetrofitClient.instance.uploadProfilePhoto(userId, body).enqueue(object : retrofit2.Callback<okhttp3.ResponseBody> {
            override fun onResponse(call: retrofit2.Call<okhttp3.ResponseBody>, response: retrofit2.Response<okhttp3.ResponseBody>) {
                if (response.isSuccessful) {
                    val newPhotoUrl = response.body()?.string()?.replace("\"", "")

                    val safeDisplayUrl = if (newPhotoUrl != null && newPhotoUrl.startsWith("http")) {
                        newPhotoUrl
                    } else if (newPhotoUrl != null && newPhotoUrl.isNotBlank()) {
                        RetrofitClient.UPLOAD_URL + newPhotoUrl.removePrefix("/").removePrefix("uploads/")
                    } else {
                        null
                    }

                    ivProfile?.let { imageView ->
                        Glide.with(this@ProfileActivity)
                            .load(safeDisplayUrl)
                            .circleCrop()
                            .into(imageView)
                    }

                    sessionManager.saveUserSession(
                        userId,
                        sessionManager.getFirstName() ?: "",
                        sessionManager.getLastName() ?: "",
                        sessionManager.getBandName() ?: "",
                        sessionManager.getEmail() ?: "",
                        newPhotoUrl
                    )
                    Toast.makeText(this@ProfileActivity, "Photo saved to server!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@ProfileActivity, "Failed to upload photo", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: retrofit2.Call<okhttp3.ResponseBody>, t: Throwable) {
                Toast.makeText(this@ProfileActivity, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun getFileFromUri(uri: Uri): File? {
        val inputStream = contentResolver.openInputStream(uri) ?: return null
        val tempFile = File.createTempFile("profile_pic", ".jpg", cacheDir)
        tempFile.outputStream().use { outputStream -> inputStream.copyTo(outputStream) }
        return tempFile
    }
}