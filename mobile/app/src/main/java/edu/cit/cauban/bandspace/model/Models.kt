package edu.cit.cauban.bandspace.model

// 1. Handshake for login responses (Flat JSON from Spring Boot)
data class AuthResponse(
    val id: Long,
    val firstName: String?,
    val lastName: String?,
    val bandName: String?,
    val email: String?,
    val profilePicture: String?,
    val message: String? = null
)

// 2. Login Data
data class LoginRequest(
    val email: String,
    val password: String
)

// 3. Registration Data
data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val bandName: String?,
    val email: String,
    val password: String
)

// 4. User model with default values
data class User(
    val id: Long,
    val firstName: String? = null,
    val lastName: String? = null,
    val bandName: String? = null,
    val email: String? = null,
    val profilePicture: String? = null,
    val verified: Boolean? = null
)

// 5. Studio Catalog Model
data class Studio(
    val id: Long,
    val name: String = "",
    val type: String = "",
    val pricePerHour: Double = 0.0,
    val capacity: Int = 0,
    val description: String = "",
    val equipmentList: String? = null,
    val status: String = "",
    val imageUrl: String? = null
)

// 6. Booking Model for reservations
data class Booking(
    val id: Long? = null,
    val user: User,
    val room: Studio,
    val bookingDate: String,
    val startTime: String,
    val durationHours: Int,
    val status: String = "PENDING"
)