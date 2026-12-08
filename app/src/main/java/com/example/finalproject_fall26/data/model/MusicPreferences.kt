
package com.example.finalproject_fall26.data.model

data class MusicPreferences(
    val preferredGenres: List<String> = emptyList(),
    val favouriteArtists: List<String> = emptyList(),
    val preferredLanguage: String = "",
    val updatedAt: Long = 0L
)
