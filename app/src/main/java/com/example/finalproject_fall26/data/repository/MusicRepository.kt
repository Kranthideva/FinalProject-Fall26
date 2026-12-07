package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.data.model.Song
import com.example.finalproject_fall26.data.remote.api.RetrofitInstance
import com.example.finalproject_fall26.BuildConfig
class MusicRepository {

    private val jamendoApi = RetrofitInstance.jamendoApi

    suspend fun getSongs(): List<Song> {

        val response = jamendoApi.getSongs(
            clientId =BuildConfig.JAMENDO_CLIENT_ID
        )

        return response.results
    }
}
