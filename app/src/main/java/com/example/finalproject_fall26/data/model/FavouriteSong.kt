package com.example.finalproject_fall26.data.model

data class FavouriteSong(
    val id: String = "",
    val name: String = "",
    val artist_name: String = "",
    val album_name: String? = null,
    val audio: String = "",
    val image: String? = null,
    val lyrics: String? = null,
    val savedAt: Long = 0L
)