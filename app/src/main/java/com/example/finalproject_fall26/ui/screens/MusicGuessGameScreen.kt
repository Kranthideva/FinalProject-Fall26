
package com.example.finalproject_fall26.ui.screens

import android.graphics.Bitmap
import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import com.example.finalproject_fall26.data.model.Song
import com.example.finalproject_fall26.data.repository.MusicRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException

private val GameBackground = Color(0xFFF5F2EA)
private val GameBlue = Color(0xFFDCEBFA)
private val GamePink = Color(0xFFF4E5EC)
private val GameText = Color(0xFF34313A)

@Composable
fun MusicGuessGameScreen(
    musicRepository: MusicRepository,
    onBackClick: () -> Unit
) {
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var rounds by remember { mutableStateOf<List<Song>>(emptyList()) }
    var roundIndex by remember { mutableIntStateOf(0) }
    var choices by remember { mutableStateOf<List<Song>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var replayKey by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var answeredSong by remember { mutableStateOf<Song?>(null) }
    var answerImage by remember { mutableStateOf<Bitmap?>(null) }

    val context = LocalContext.current

    fun createChoices(correctSong: Song, allSongs: List<Song>): List<Song> {
        val otherSongs = allSongs.filter {
            it.id != correctSong.id && it.name != correctSong.name
        }

        return (otherSongs.shuffled().take(2) + correctSong).shuffled()
    }

    LaunchedEffect(Unit) {
        try {
            val loadedSongs = musicRepository.getSongs()
                .filter { it.audio.isNotBlank() && it.name.isNotBlank() }
                .distinctBy { it.name }

            if (loadedSongs.size < 3) {
                errorMessage = "Not enough songs available. Please try again."
            } else {
                songs = loadedSongs
                rounds = loadedSongs.shuffled()
                choices = createChoices(rounds.first(), loadedSongs)
            }
        } catch (e: Exception) {
            errorMessage = "Unable to load songs. Please try again."
        } finally {
            loading = false
        }
    }

    val currentSong = rounds.getOrNull(roundIndex)

    LaunchedEffect(answeredSong?.image) {
        answerImage = null

        val imageUrl = answeredSong?.image

        if (!imageUrl.isNullOrBlank()) {
            try {
                val request = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .allowHardware(false)
                    .build()

                val result = ImageLoader(context).execute(request)
                answerImage = result.drawable?.toBitmap()
            } catch (e: Exception) {
                answerImage = null
            }
        }
    }

    LaunchedEffect(currentSong?.id, replayKey, answeredSong?.id) {
        if (answeredSong != null) return@LaunchedEffect

        val song = currentSong ?: return@LaunchedEffect

        val player = MediaPlayer()
        val prepared = CompletableDeferred<Unit>()

        try {
            playbackError = null
            isPlaying = true

            player.setDataSource(song.audio)

            player.setOnPreparedListener {
                it.start()
                prepared.complete(Unit)
            }

            player.setOnErrorListener { _, _, _ ->
                prepared.completeExceptionally(
                    Exception("Unable to play audio.")
                )
                true
            }

            player.prepareAsync()

            prepared.await()
            delay(20_000)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            playbackError = "Unable to play this song."
        } finally {
            try {
                player.release()
            } catch (_: Exception) {
            }
            isPlaying = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GameBackground)
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Music Guessing Game",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = GameText
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            loading -> {
                CircularProgressIndicator()
                Text(
                    text = "Loading songs...",
                    fontSize = 20.sp,
                    color = GameText
                )
            }

            errorMessage != null -> {
                Text(
                    text = errorMessage!!,
                    fontSize = 20.sp,
                    color = GameText
                )

                Button(onClick = {
                    loading = true
                    errorMessage = null
                    rounds = emptyList()
                    roundIndex = 0
                    choices = emptyList()
                    replayKey++
                }) {
                    Text("Try Again")
                }
            }

            answeredSong != null -> {
                Text(
                    text = "Correct!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = GameText
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (answerImage != null) {
                    Image(
                        bitmap = answerImage!!.asImageBitmap(),
                        contentDescription = "Song artwork",
                        modifier = Modifier.size(200.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = answeredSong!!.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = GameText
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Artist: ${answeredSong!!.artist_name}",
                    fontSize = 20.sp,
                    color = GameText
                )

                if (!answeredSong!!.album_name.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Album: ${answeredSong!!.album_name}",
                        fontSize = 20.sp,
                        color = GameText
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        roundIndex++

                        val nextSong = rounds.getOrNull(roundIndex)

                        choices = if (nextSong != null) {
                            createChoices(nextSong, songs)
                        } else {
                            emptyList()
                        }

                        answeredSong = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GameBlue,
                        contentColor = GameText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp)
                ) {
                    Text("Next", fontSize = 22.sp)
                }
            }

            currentSong == null -> {
                Text(
                    text = "Well done!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = GameText
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        rounds = songs.shuffled()
                        roundIndex = 0
                        choices = createChoices(rounds.first(), songs)
                        replayKey++
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GameBlue,
                        contentColor = GameText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp)
                ) {
                    Text("Play Again", fontSize = 22.sp)
                }
            }

            else -> {
                Text(
                    text = "Round ${roundIndex + 1} of ${rounds.size}",
                    fontSize = 22.sp,
                    color = GameText
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Listen to the music and choose the correct song.",
                    fontSize = 20.sp,
                    color = GameText
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { replayKey++ },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GamePink,
                        contentColor = GameText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp)
                ) {
                    Text(
                        if (isPlaying) "Playing..." else "Replay Audio",
                        fontSize = 22.sp
                    )
                }

                if (playbackError != null) {
                    Text(
                        text = playbackError!!,
                        color = GameText,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                choices.forEach { song ->
                    Button(
                        onClick = {
                            if (song.id == currentSong.id) {
                                answeredSong = currentSong
                            } else {
                                choices = choices.filterNot {
                                    it.id == song.id
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GameBlue,
                            contentColor = GameText
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(75.dp)
                    ) {
                        Text(
                            text = song.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text(
                "Back",
                fontSize = 20.sp,
                color = GameText
            )
        }
    }
}
