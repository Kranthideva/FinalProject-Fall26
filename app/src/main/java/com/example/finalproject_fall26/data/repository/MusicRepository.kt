
package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.BuildConfig
import com.example.finalproject_fall26.data.model.MusicPreferences
import com.example.finalproject_fall26.data.model.Song
import com.example.finalproject_fall26.data.remote.api.RetrofitInstance

class MusicRepository {

    private val jamendoApi = RetrofitInstance.jamendoApi

    suspend fun getSongs(): List<Song> {
        val response = jamendoApi.getSongs(
            clientId = BuildConfig.JAMENDO_CLIENT_ID
        )

        return response.results
    }

    suspend fun getSongs(
        preferences: MusicPreferences
    ): List<Song> {

        val genres = preferences.preferredGenres
            .takeIf { it.isNotEmpty() }
            ?.joinToString(" ") { it.lowercase() }

        val language = getLanguageCode(
            preferences.preferredLanguage
        )

        var songs = jamendoApi.getSongs(
            clientId = BuildConfig.JAMENDO_CLIENT_ID,
            genres = genres,
            language = language
        ).results

        // If no songs match, load songs without preference filters.
        if (songs.isEmpty()) {
            songs = getSongs()
        }

        // Prefer songs by the caregiver's selected artists.
        if (preferences.favouriteArtists.isNotEmpty()) {

            val matchingArtistSongs = songs.filter { song ->
                preferences.favouriteArtists.any { artist ->
                    song.artist_name.contains(
                        artist.trim(),
                        ignoreCase = true
                    )
                }
            }

            // Keep the available songs if no artist matches.
            if (matchingArtistSongs.isNotEmpty()) {
                songs = matchingArtistSongs
            }
        }

        return songs
    }

    private fun getLanguageCode(language: String): String? {

        return when (language.trim().lowercase()) {
            "english" -> "en"
            "french" -> "fr"
            "spanish" -> "es"
            "german" -> "de"
            "polish" -> "pl"
            "italian" -> "it"
            "russian" -> "ru"
            "portuguese" -> "pt"
            "japanese" -> "ja"
            else -> language.trim()
                .lowercase()
                .takeIf { it.length == 2 }
        }
    }
}
