
package com.example.finalproject_fall26.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject_fall26.data.model.Song
import com.example.finalproject_fall26.data.repository.MusicRepository
import com.example.finalproject_fall26.data.repository.MusicPreferencesRepository
import com.example.finalproject_fall26.data.repository.FavouriteSongRepository
import kotlinx.coroutines.launch

@Composable
fun MusicPlayerScreen(
    musicRepository: MusicRepository,
    preferencesRepository: MusicPreferencesRepository,
    favouriteSongRepository: FavouriteSongRepository,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var songs by remember {
        mutableStateOf<List<Song>>(emptyList())
    }
    var favouriteIds by remember {
        mutableStateOf<Set<String>>(emptySet())
    }
    var isLoading by remember {
        mutableStateOf(true)
    }
    var message by remember {
        mutableStateOf("")
    }

    var mediaPlayer by remember {
        mutableStateOf<MediaPlayer?>(null)
    }
    var currentSongId by remember {
        mutableStateOf<String?>(null)
    }
    var isPlaying by remember {
        mutableStateOf(false)
    }
    var isPreparing by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        isLoading = true

        try {
            val preferences = preferencesRepository
                .getMusicPreferences()
                .getOrThrow()

            songs = if (preferences != null) {
                musicRepository.getSongs(preferences)
            } else {
                musicRepository.getSongs()
            }

            favouriteIds = favouriteSongRepository
                .getFavouriteSongs()
                .getOrThrow()
                .map { it.id }
                .toSet()

        } catch (e: Exception) {
            message = "Unable to load music."
        }

        isLoading = false
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F2EA))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Music Player",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF40364D)
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            isLoading -> {
                CircularProgressIndicator(
                    color = Color(0xFF8C78AD)
                )
            }

            songs.isEmpty() -> {
                Text(
                    text = message.ifEmpty {
                        "No songs found for your preferences."
                    },
                    fontSize = 22.sp,
                    color = Color(0xFF40364D)
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(songs, key = { it.id }) { song ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE8DDF8)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = song.name,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF40364D)
                                    )

                                    Spacer(
                                        modifier = Modifier.height(6.dp)
                                    )

                                    Text(
                                        text = song.artist_name,
                                        fontSize = 18.sp,
                                        color = Color(0xFF40364D)
                                    )
                                }

                                // Play / Pause button
                                TextButton(
                                    enabled = !isPreparing,
                                    onClick = {
                                        try {
                                            if (
                                                currentSongId == song.id &&
                                                mediaPlayer != null
                                            ) {
                                                if (isPlaying) {
                                                    mediaPlayer?.pause()
                                                    isPlaying = false
                                                } else {
                                                    mediaPlayer?.start()
                                                    isPlaying = true
                                                }
                                            } else {
                                                mediaPlayer?.release()
                                                mediaPlayer = null

                                                isPlaying = false
                                                isPreparing = true
                                                currentSongId = song.id

                                                val player = MediaPlayer()

                                                mediaPlayer = player

                                                player.setOnPreparedListener {
                                                    it.start()
                                                    isPlaying = true
                                                    isPreparing = false
                                                }

                                                player.setOnCompletionListener {
                                                    isPlaying = false
                                                    isPreparing = false
                                                    currentSongId = null
                                                    mediaPlayer?.release()
                                                    mediaPlayer = null
                                                }

                                                player.setOnErrorListener { mp, _, _ ->
                                                    mp.release()
                                                    mediaPlayer = null
                                                    currentSongId = null
                                                    isPlaying = false
                                                    isPreparing = false
                                                    message = "Unable to play this song."
                                                    true
                                                }

                                                player.setDataSource(song.audio)
                                                player.prepareAsync()
                                            }
                                        } catch (e: Exception) {
                                            mediaPlayer?.release()
                                            mediaPlayer = null
                                            currentSongId = null
                                            isPlaying = false
                                            isPreparing = false
                                            message = "Unable to play this song."
                                        }
                                    }
                                ) {
                                    Text(
                                        text = if (
                                            currentSongId == song.id && isPlaying
                                        ) "Ⅱ" else "▶",
                                        fontSize = 30.sp,
                                        color = Color(0xFF8C78AD)
                                    )
                                }

                                // Favourite button
                                TextButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            if (song.id in favouriteIds) {
                                                favouriteSongRepository
                                                    .removeFavouriteSong(song.id)
                                                    .onSuccess {
                                                        favouriteIds =
                                                            favouriteIds - song.id
                                                    }
                                                    .onFailure {
                                                        message =
                                                            "Unable to remove favourite."
                                                    }
                                            } else {
                                                favouriteSongRepository
                                                    .saveFavouriteSong(song)
                                                    .onSuccess {
                                                        favouriteIds =
                                                            favouriteIds + song.id
                                                    }
                                                    .onFailure {
                                                        message =
                                                            "Unable to save favourite."
                                                    }
                                            }
                                        }
                                    }
                                ) {
                                    Text(
                                        text = if (
                                            song.id in favouriteIds
                                        ) "♥" else "♡",
                                        fontSize = 34.sp,
                                        color = if (song.id in favouriteIds) {
                                            Color(0xFFE58AA8)
                                        } else {
                                            Color(0xFF8C78AD)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (message.isNotEmpty() && songs.isNotEmpty()) {
            Text(
                text = message,
                color = Color(0xFF40364D),
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF4E5EC),
                contentColor = Color(0xFF40364D)
            )
        ) {
            Text(
                "Back",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
