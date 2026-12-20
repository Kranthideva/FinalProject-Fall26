
package com.example.finalproject_fall26.data.remote.api

import com.example.finalproject_fall26.data.model.JamendoResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface JamendoApi {

    @GET("tracks/")
    suspend fun getSongs(
        @Query("client_id") clientId: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 30,
        @Query("audioformat") audioFormat: String = "mp31",
        @Query("include") include: String = "musicinfo",
        @Query("vocalinstrumental") vocalinstrumental: String = "vocal",
        @Query("fuzzytags") genres: String? = null,
        @Query("lang") language: String? = null
    ): JamendoResponse
}
