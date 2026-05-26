package edu.cit.cauban.bandspace.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 1. Centralized Port 8081 for all network calls
    const val BASE_URL = "http://10.0.2.2:8081/"

    // 2. Centralized URL for Glide to fetch profile photos
    const val UPLOAD_URL = "${BASE_URL}uploads/"

    val instance: BandSpaceApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BandSpaceApi::class.java)
    }
}