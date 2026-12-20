
package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject_fall26.data.model.MusicPreferences
import com.example.finalproject_fall26.data.repository.MusicPreferencesRepository
import kotlinx.coroutines.launch

private val MusicPreferencesBackground = Color(0xFFF5F2EA)
private val MusicPreferencesLavender = Color(0xFFE8DDF8)
private val MusicPreferencesBlue = Color(0xFFDCEBFA)
private val MusicPreferencesText = Color(0xFF40364D)

private val musicGenres = listOf(
    "Classical",
    "Pop",
    "Rock",
    "Jazz",
    "Country",
    "Folk",
    "Oldies",
    "Instrumental"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MusicPreferencesScreen(
    repository: MusicPreferencesRepository,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var selectedGenres by remember {
        mutableStateOf(setOf<String>())
    }

    var favouriteArtists by remember {
        mutableStateOf("")
    }

    var preferredLanguage by remember {
        mutableStateOf("")
    }

    var message by remember {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        isLoading = true

        repository.getMusicPreferences().onSuccess { preferences ->
            preferences?.let {
                selectedGenres = it.preferredGenres.toSet()
                favouriteArtists = it.favouriteArtists.joinToString(", ")
                preferredLanguage = it.preferredLanguage
            }
        }.onFailure {
            message = "Unable to load preferences."
        }

        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MusicPreferencesBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Music Preferences",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MusicPreferencesText
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Preferred Music Genres",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MusicPreferencesText
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            musicGenres.forEach { genre ->
                FilterChip(
                    selected = genre in selectedGenres,
                    onClick = {
                        selectedGenres = if (genre in selectedGenres) {
                            selectedGenres - genre
                        } else {
                            selectedGenres + genre
                        }
                    },
                    label = {
                        Text(genre, fontSize = 16.sp)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MusicPreferencesLavender,
                        selectedLabelColor = MusicPreferencesText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Favourite Artists",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MusicPreferencesText
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = favouriteArtists,
            onValueChange = { favouriteArtists = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Enter artist names separated by commas")
            },
            shape = RoundedCornerShape(16.dp),
            singleLine = false
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Preferred Language",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MusicPreferencesText
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = preferredLanguage,
            onValueChange = { preferredLanguage = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Enter preferred language")
            },
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    isLoading = true
                    message = ""

                    val preferences = MusicPreferences(
                        preferredGenres = selectedGenres.toList(),
                        favouriteArtists = favouriteArtists
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() },
                        preferredLanguage = preferredLanguage.trim()
                    )

                    repository.saveMusicPreferences(preferences)
                        .onSuccess {
                            message = "Music preferences saved successfully."
                        }
                        .onFailure {
                            message = "Unable to save music preferences."
                        }

                    isLoading = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MusicPreferencesLavender,
                contentColor = MusicPreferencesText
            ),
            enabled = !isLoading
        ) {
            Text(
                text = "Save Preferences",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                fontSize = 16.sp,
                color = MusicPreferencesText
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MusicPreferencesBlue,
                contentColor = MusicPreferencesText
            )
        ) {
            Text(
                text = "Back",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
