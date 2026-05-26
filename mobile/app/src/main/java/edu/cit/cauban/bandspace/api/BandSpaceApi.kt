package edu.cit.cauban.bandspace.api

import edu.cit.cauban.bandspace.model.*
import retrofit2.Call
import retrofit2.http.*

interface BandSpaceApi {

    @POST("api/auth/register")
    fun registerUser(@Body request: RegisterRequest): Call<okhttp3.ResponseBody>

    @POST("api/auth/login")
    fun loginUser(@Body request: LoginRequest): Call<AuthResponse>

    @POST("api/auth/google")
    fun googleLogin(@Body request: Map<String, String>): Call<AuthResponse>

    @GET("api/auth/{id}")
    fun getUserById(@Path("id") id: Long): Call<User>

    @GET("api/rooms")
    fun getAllRooms(): Call<List<Studio>>

    @POST("api/bookings")
    fun createBooking(@Body booking: Booking): Call<Booking>

    @GET("api/bookings/room/{id}")
    fun getBookingsByRoom(@Path("id") roomId: Long): Call<List<Booking>>

    @GET("api/bookings/user/{id}")
    fun getBookingsByUser(@Path("id") userId: Long): Call<List<Booking>>

    @PUT("api/auth/profile/{id}")
    fun updateUser(@Path("id") id: Long, @Body user: User): Call<User>

    @Multipart
    @POST("api/auth/{id}/upload-photo")
    fun uploadProfilePhoto(
        @Path("id") id: Long,
        @Part photo: okhttp3.MultipartBody.Part
    ): Call<okhttp3.ResponseBody>

    @POST("api/auth/resend-verification")
    fun resendVerification(@Body body: Map<String, Long>): Call<okhttp3.ResponseBody>
}