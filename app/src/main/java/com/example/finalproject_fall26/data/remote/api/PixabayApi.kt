package com.example.finalproject_fall26.data.remote.api

import com.example.finalproject_fall26.data.model.PixabayResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PixabayApi {

    @GET("api/")
    suspend fun getPictures(
        @Query("key") apiKey: String,
        @Query("q") searchQuery: String,
        @Query("image_type") imageType: String = "photo",
        @Query("per_page") perPage: Int = 20,
        @Query("safesearch") safeSearch: Boolean = true
    ): PixabayResponse
}

