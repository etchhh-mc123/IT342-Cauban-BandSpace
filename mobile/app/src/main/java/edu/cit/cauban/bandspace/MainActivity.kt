package edu.cit.cauban.bandspace

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.bumptech.glide.Glide
import com.google.android.material.navigation.NavigationView
import edu.cit.cauban.bandspace.api.RetrofitClient
import edu.cit.cauban.bandspace.model.User
import edu.cit.cauban.bandspace.util.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var sessionManager: SessionManager

    private lateinit var tvUserName: TextView
    private lateinit var ivProfile: ImageView

    // REMOVED: Hardcoded EMULATOR_BASE_URL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val navView = findViewById<NavigationView>(R.id.nav_view)
        val headerView = navView.getHeaderView(0)

        tvUserName = headerView.findViewById(R.id.tvUserName)
        ivProfile = headerView.findViewById(R.id.ivProfilePic)
        val tvLogout = headerView.findViewById<TextView>(R.id.tvLogout)

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> drawerLayout.closeDrawer(GravityCompat.START)
                R.id.nav_studios -> startActivity(Intent(this, StudiosActivity::class.java))
                R.id.nav_bookings -> startActivity(Intent(this, BookingsActivity::class.java))
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        tvLogout.setOnClickListener {
            sessionManager.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        ivProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            drawerLayout.closeDrawer(GravityCompat.START)
        }

        // FIXED: Replace deprecated onBackPressed() with OnBackPressedCallback
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        findViewById<android.widget.Button>(R.id.btnBrowse)?.setOnClickListener {
            startActivity(Intent(this, StudiosActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()

        // 1. Instantly load local data to prevent a blank UI
        updateSidebarUI()

        // 2. Silently fetch fresh data in the background
        val userId = sessionManager.getUserId()
        if (userId != -1L) {
            RetrofitClient.instance.getUserById(userId).enqueue(object : Callback<User> {
                override fun onResponse(call: Call<User>, response: Response<User>) {
                    if (response.isSuccessful && response.body() != null) {
                        val freshUser = response.body()!!

                        // Update local session storage
                        sessionManager.saveUserSession(
                            freshUser.id,
                            freshUser.firstName ?: "",
                            freshUser.lastName ?: "",
                            freshUser.bandName ?: "",
                            freshUser.email ?: "",
                            freshUser.profilePicture
                        )

                        // Update UI with fresh data dynamically
                        updateSidebarUI()
                    }
                }
                override fun onFailure(call: Call<User>, t: Throwable) {
                    // Silently fail - user just keeps seeing their local cached data
                }
            })
        }
    }

    private fun updateSidebarUI() {
        tvUserName.text = sessionManager.getUserName()
        val rawProfilePic = sessionManager.getProfilePic()

        // --- UPDATED: Uses centralized UPLOAD_URL from RetrofitClient ---
        val displayUrl = if (!rawProfilePic.isNullOrEmpty()) {
            if (rawProfilePic.startsWith("http")) {
                rawProfilePic
            } else {
                // Ensures the URL path is properly formatted regardless of leading slashes
                RetrofitClient.UPLOAD_URL + rawProfilePic.removePrefix("/").removePrefix("uploads/")
            }
        } else {
            null
        }

        Glide.with(this)
            .load(displayUrl)
            .placeholder(R.drawable.ic_user_placeholder)
            .circleCrop()
            .into(ivProfile)
    }

}