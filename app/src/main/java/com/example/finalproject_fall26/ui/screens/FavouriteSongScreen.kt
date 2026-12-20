
package com.example.finalproject_fall26.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject_fall26.data.model.FavouriteSong
import com.example.finalproject_fall26.data.repository.FavouriteSongRepository
import kotlinx.coroutines.launch

private val FavouriteBackground = Color(0xFFF5F2EA)
private val FavouriteLavender = Color(0xFFE8DDF8)
private val FavouriteText = Color(0xFF40364D)
private val FavouritePurple = Color(0xFF8C78AD)
private val FavouritePink = Color(0xFFE58AA8)

@Composable
fun FavouriteSongsScreen(
    repository: FavouriteSongRepository,
    onBackClick: () -> Unit
) {
    var favouriteSongs by remember {
        mutableStateOf<List<FavouriteSong>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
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

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val result = repository.getFavouriteSongs()

        result.onSuccess {
            favouriteSongs = it
        }.onFailure {
            errorMessage = "Unable to load favourite songs."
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
            .background(FavouriteBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "My Favourite Songs",
            style = MaterialTheme.typography.headlineLarge,
            color = FavouriteText
        )

        Spacer(modifier = Modifier.height(24.dp))

        when {
            isLoading -> {
                CircularProgressIndicator(
                    color = FavouritePurple
                )
            }

            errorMessage != null -> {
                Text(
                    text = errorMessage!!,
                    fontSize = 18.sp,
                    color = FavouriteText
                )
            }

            favouriteSongs.isEmpty() -> {
                Text(
                    text = "Your favourite songs will appear here.",
                    fontSize = 18.sp,
                    color = FavouriteText
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(favouriteSongs, key = { it.id }) { song ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = FavouriteLavender
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = song.name,
                                        fontSize = 20.sp,
                                        color = FavouriteText
                                    )

                                    Spacer(modifier = Modifier.height(5.dp))

                                    Text(
                                        text = song.artist_name,
                                        fontSize = 17.sp,
                                        color = FavouriteText
                                    )

                                    if (!song.album_name.isNullOrBlank()) {
                                        Text(
                                            text = song.album_name,
                                            fontSize = 15.sp,
                                            color = FavouriteText
                                        )
                                    }
                                }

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
                                                    errorMessage =
                                                        "Unable to play this song."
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
                                            errorMessage =
                                                "Unable to play this song."
                                        }
                                    }
                                ) {
                                    Text(
                                        text = if (
                                            currentSongId == song.id && isPlaying
                                        ) "Ⅱ" else "▶",
                                        fontSize = 26.sp,
                                        color = FavouritePurple
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            try {
                                                repository.removeFavouriteSong(song.id)

                                                if (currentSongId == song.id) {
                                                    mediaPlayer?.release()
                                                    mediaPlayer = null
                                                    currentSongId = null
                                                    isPlaying = false
                                                    isPreparing = false
                                                }

                                                favouriteSongs =
                                                    favouriteSongs.filterNot {
                                                        it.id == song.id
                                                    }
                                            } catch (e: Exception) {
                                                errorMessage =
                                                    "Unable to remove this favourite song."
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Remove from favourites",
                                        tint = FavouritePink,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = FavouritePurple,
                contentColor = Color.White
            ),
            modifier = Modifier.height(52.dp)
        ) {
            Text(
                text = "Back",
                fontSize = 18.sp
            )
        }
    }
}
