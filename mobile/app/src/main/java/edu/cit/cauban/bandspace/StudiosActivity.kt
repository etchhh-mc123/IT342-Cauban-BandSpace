package edu.cit.cauban.bandspace

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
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
import edu.cit.cauban.bandspace.model.User
import edu.cit.cauban.bandspace.util.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class StudiosActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var sessionManager: SessionManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvUserName: TextView
    private lateinit var ivProfile: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)
        setContentView(R.layout.activity_studios)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        val toggle = ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val navView = findViewById<NavigationView>(R.id.nav_view)
        val headerView = navView.getHeaderView(0)

        tvUserName = headerView.findViewById(R.id.tvUserName)
        ivProfile = headerView.findViewById(R.id.ivProfilePic)
        val tvLogout = headerView.findViewById<TextView>(R.id.tvLogout)

        ivProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            drawerLayout.closeDrawer(GravityCompat.START)
        }

        tvLogout.setOnClickListener {
            sessionManager.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        recyclerView = findViewById(R.id.rvStudios)
        recyclerView.layoutManager = LinearLayoutManager(this)
        fetchStudios()

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> startActivity(Intent(this, MainActivity::class.java))
                R.id.nav_bookings -> startActivity(Intent(this, BookingsActivity::class.java))
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        updateSidebarUI()

        val userId = sessionManager.getUserId()
        if (userId != -1L) {
            RetrofitClient.instance.getUserById(userId).enqueue(object : Callback<User> {
                override fun onResponse(call: Call<User>, response: Response<User>) {
                    if (response.isSuccessful && response.body() != null) {
                        val freshUser = response.body()!!
                        sessionManager.saveUserSession(
                            freshUser.id,
                            freshUser.firstName ?: "",
                            freshUser.lastName ?: "",
                            freshUser.bandName ?: "",
                            freshUser.email ?: "",
                            freshUser.profilePicture
                        )
                        updateSidebarUI()
                    }
                }
                override fun onFailure(call: Call<User>, t: Throwable) {}
            })
        }
    }

    private fun updateSidebarUI() {
        tvUserName.text = sessionManager.getUserName()
        val rawProfilePic = sessionManager.getProfilePic()

        val displayUrl = if (!rawProfilePic.isNullOrEmpty()) {
            if (rawProfilePic.startsWith("http")) {
                rawProfilePic
            } else {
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

    private fun fetchStudios() {
        RetrofitClient.instance.getAllRooms().enqueue(object : Callback<List<Studio>> {
            override fun onResponse(call: Call<List<Studio>>, response: Response<List<Studio>>) {
                if (response.isSuccessful) {
                    val studios = response.body() ?: emptyList()
                    recyclerView.adapter = StudioAdapter(studios)
                }
            }
            override fun onFailure(call: Call<List<Studio>>, t: Throwable) {}
        })
    }
}