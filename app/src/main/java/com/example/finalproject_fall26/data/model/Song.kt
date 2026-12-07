package com.example.finalproject_fall26.data.model

data class Song(
    val id: String,
    val name: String,
    val artist_name: String,
    val album_name: String?,
    val audio: String,
    val image: String?,
    val lyrics: String?
)
