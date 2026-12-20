
package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.data.model.Picture
import com.example.finalproject_fall26.data.remote.api.RetrofitInstance
import com.example.finalproject_fall26.BuildConfig

class PictureRepository {

    private val pixabayApi = RetrofitInstance.pixabayApi

    suspend fun getPictures(
        searchQuery: String
    ): List<Picture> {

        val query = searchQuery
            .trim()
            .take(100)

        val response = pixabayApi.getPictures(
            apiKey = BuildConfig.PIXABAY_API_KEY,
            searchQuery = query
        )

        return response.hits
    }
}
