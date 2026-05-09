package edu.cit.cauban.bandspace

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.navigation.NavigationView
import edu.cit.cauban.bandspace.api.RetrofitClient
import edu.cit.cauban.bandspace.model.Studio
import edu.cit.cauban.bandspace.util.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class StudiosActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var sessionManager: SessionManager
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)
        setContentView(R.layout.activity_studios)

        // 1. Setup Toolbar & Drawer Toggle
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        val toggle = ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // 2. IMPORTANT: Setup the Header and Logout Listener[cite: 6]
        val navView = findViewById<NavigationView>(R.id.nav_view)
        val headerView = navView.getHeaderView(0)

        val tvUserName = headerView.findViewById<TextView>(R.id.tvUserName)
        val ivProfile = headerView.findViewById<ImageView>(R.id.ivProfilePic)
        val tvLogout = headerView.findViewById<TextView>(R.id.tvLogout)

        // Populate header data[cite: 6]
        tvUserName.text = sessionManager.getUserName()
        Glide.with(this)
            .load(sessionManager.getProfilePic())
            .placeholder(R.drawable.ic_user_placeholder)
            .circleCrop()
            .into(ivProfile)

        // FIXED: Explicit logout logic for this activity[cite: 6]
        tvLogout.setOnClickListener {
            Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
            sessionManager.logout()
            val intent = Intent(this, LoginActivity::class.java)
            // Clear the backstack so the user can't press 'Back' to get back in[cite: 10]
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // 3. RecyclerView Setup
        recyclerView = findViewById(R.id.rvStudios)
        recyclerView.layoutManager = LinearLayoutManager(this)
        fetchStudios()

        // 4. Handle Menu Item Navigation
        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> startActivity(Intent(this, MainActivity::class.java))
                R.id.nav_bookings -> startActivity(Intent(this, BookingsActivity::class.java))
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun fetchStudios() {
        RetrofitClient.instance.getAllRooms().enqueue(object : Callback<List<Studio>> {
            override fun onResponse(call: Call<List<Studio>>, response: Response<List<Studio>>) {
                if (response.isSuccessful) {
                    val studios = response.body() ?: emptyList()
                    recyclerView.adapter = StudioAdapter(studios)
                }
            }
            override fun onFailure(call: Call<List<Studio>>, t: Throwable) {
                Toast.makeText(this@StudiosActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}