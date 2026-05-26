package edu.cit.cauban.bandspace.util

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("BandSpacePrefs", Context.MODE_PRIVATE)

    fun saveUserSession(id: Long, firstName: String, lastName: String, bandName: String, email: String, profilePic: String?) {
        val editor = prefs.edit()
        editor.putLong("user_id", id)
        editor.putString("first_name", firstName)
        editor.putString("last_name", lastName)
        editor.putString("band_name", bandName)
        editor.putString("user_email", email)
        editor.putString("profile_pic", profilePic)
        editor.apply()
    }

    fun getUserId(): Long = prefs.getLong("user_id", -1L)
    fun getUserName(): String {
        val first = prefs.getString("first_name", "") ?: ""
        val last = prefs.getString("last_name", "") ?: ""
        val fullName = "$first $last".trim()
        return if (fullName.isEmpty()) "Guest Artist" else fullName
    }
    fun getFirstName(): String? = prefs.getString("first_name", "")
    fun getLastName(): String? = prefs.getString("last_name", "")
    fun getBandName(): String? = prefs.getString("band_name", "The Increments")
    fun getEmail(): String? = prefs.getString("user_email", "")
    fun getProfilePic(): String? = prefs.getString("profile_pic", "")

    fun logout() {
        prefs.edit().clear().apply()
    }
}