package com.example.finalproject_fall26.data.remote.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Reusable Retrofit configuration instance.
 *
 * Students should update the BASE_URL to point to their approved REST API
 * and create their own API service interfaces and response data classes in Milestone 1.
 */
object RetrofitInstance {

    private const val  JAMENDO_BASE_URL= "https://api.jamendo.com/v3.0/"
    private const val PIXABAY_BASE_URL = "https://pixabay.com/"

    val jamendoApi: JamendoApi by lazy {

        Retrofit.Builder()
            .baseUrl(JAMENDO_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JamendoApi::class.java)
    }
    val pixabayApi: PixabayApi by lazy {
        Retrofit.Builder()
            .baseUrl(PIXABAY_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PixabayApi::class.java)
    }
}