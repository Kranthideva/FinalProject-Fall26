
package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.finalproject_fall26.data.model.Picture
import com.example.finalproject_fall26.data.repository.PictureRepository
import com.example.finalproject_fall26.data.repository.PicturePreferencesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class MatchCard(
    val cardId: Int,
    val picture: Picture,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

@Composable
fun MatchPicturesScreen(
    pictureRepository: PictureRepository,
    picturePreferencesRepository: PicturePreferencesRepository,
    onBackClick: () -> Unit
) {
    val cards = remember { mutableStateListOf<MatchCard>() }

    var gamePictures by remember {
        mutableStateOf<List<Picture>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    var pendingMismatch by remember {
        mutableStateOf<Pair<Int, Int>?>(null)
    }

    LaunchedEffect(reloadKey) {
        loading = true
        errorMessage = null
        cards.clear()
        gamePictures = emptyList()
        pendingMismatch = null

        try {
            val preferences = picturePreferencesRepository
                .getPicturePreferences()
                .getOrThrow()

            val searchQuery = (
                    preferences?.preferredCategories.orEmpty() +
                            preferences?.selectedTags.orEmpty()
                    ).joinToString(" ")

            if (searchQuery.isBlank()) {
                throw Exception(
                    "Please select picture preferences first."
                )
            }

            val pictures = withContext(Dispatchers.IO) {
                pictureRepository.getPictures(searchQuery)
            }

            val uniquePictures = pictures.distinctBy { it.id }

            if (uniquePictures.size < 2) {
                throw Exception(
                    "Not enough pictures found. Please try again."
                )
            }

            gamePictures = uniquePictures
                .shuffled()
                .take(6)

            val shuffledCards = gamePictures
                .flatMap { picture ->
                    listOf(picture, picture)
                }
                .shuffled()
                .mapIndexed { index, picture ->
                    MatchCard(
                        cardId = index,
                        picture = picture
                    )
                }

            cards.addAll(shuffledCards)

        } catch (e: Exception) {
            errorMessage = e.message ?: "Unable to load pictures."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(pendingMismatch) {
        val mismatch = pendingMismatch ?: return@LaunchedEffect

        delay(1000)

        val first = mismatch.first
        val second = mismatch.second

        cards[first] = cards[first].copy(isFaceUp = false)
        cards[second] = cards[second].copy(isFaceUp = false)

        pendingMismatch = null
    }

    val completed = cards.isNotEmpty() &&
            cards.all { it.isMatched }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Match Pictures",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(12.dp))

        Button(onClick = onBackClick) {
            Text("Back")
        }

        Spacer(Modifier.height(16.dp))

        when {
            loading -> {
                CircularProgressIndicator()
                Text("Loading preferred pictures...")
            }

            errorMessage != null -> {
                Text(errorMessage!!)

                Button(onClick = {
                    reloadKey++
                }) {
                    Text("Try Again")
                }
            }

            completed -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFE8DDF8),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎉",
                        fontSize = 48.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Wonderful!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF40364D)
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "You found all the matching pictures!",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF40364D)
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            cards.clear()

                            cards.addAll(
                                gamePictures
                                    .flatMap { picture ->
                                        listOf(picture, picture)
                                    }
                                    .shuffled()
                                    .mapIndexed { index, picture ->
                                        MatchCard(
                                            cardId = index,
                                            picture = picture
                                        )
                                    }
                            )

                            pendingMismatch = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8C78AD)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Play Again",
                            fontSize = 20.sp
                        )
                    }
                }
            }
            cards.isNotEmpty() -> {
                Text("Find the matching pictures")

                Spacer(Modifier.height(12.dp))

                Text(
                    "Pairs found: ${cards.count { it.isMatched } / 2} / ${gamePictures.size}"
                )

                Spacer(Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        cards,
                        key = { _, card -> card.cardId }
                    ) { index, card ->

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .background(
                                    color = if (card.isFaceUp || card.isMatched) {
                                        Color.White
                                    } else {
                                        Color(0xFFE8DDF8)
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(
                                    enabled = !card.isFaceUp &&
                                            !card.isMatched &&
                                            pendingMismatch == null
                                ) {
                                    cards[index] = card.copy(
                                        isFaceUp = true
                                    )

                                    val flippedCards = cards.indices.filter {
                                        cards[it].isFaceUp &&
                                                !cards[it].isMatched
                                    }

                                    if (flippedCards.size == 2) {
                                        val first = flippedCards[0]
                                        val second = flippedCards[1]

                                        if (
                                            cards[first].picture.id ==
                                            cards[second].picture.id
                                        ) {
                                            cards[first] = cards[first].copy(
                                                isMatched = true
                                            )

                                            cards[second] = cards[second].copy(
                                                isMatched = true
                                            )
                                        } else {
                                            pendingMismatch = Pair(
                                                first,
                                                second
                                            )
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (card.isFaceUp || card.isMatched) {
                                AsyncImage(
                                    model = card.picture.largeImageURL
                                        ?: card.picture.webformatURL,
                                    contentDescription = "Matching picture",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = "?",
                                    fontSize = 36.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
