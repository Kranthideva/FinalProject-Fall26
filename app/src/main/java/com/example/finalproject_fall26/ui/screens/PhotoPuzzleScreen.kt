
package com.example.finalproject_fall26.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import com.example.finalproject_fall26.data.repository.PictureRepository
import com.example.finalproject_fall26.data.repository.PicturePreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PhotoPuzzleScreen(
    pictureRepository: PictureRepository,
    picturePreferencesRepository: PicturePreferencesRepository,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val imageLoader = remember(context) { ImageLoader(context) }

    var reloadKey by remember { mutableIntStateOf(0) }

    val rows = 3
    val columns = 2

    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var tiles by remember { mutableStateOf<List<Bitmap>>(emptyList()) }

    val order = remember { mutableStateListOf<Int>() }
    var selectedTile by remember { mutableIntStateOf(-1) }

    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var completed by remember { mutableStateOf(false) }

    LaunchedEffect(reloadKey) {
        loading = true
        errorMessage = null
        sourceBitmap = null
        tiles = emptyList()
        order.clear()
        selectedTile = -1
        completed = false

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
                    "The caregiver has not saved any picture preferences."
                )
            }

            val pictures = withContext(Dispatchers.IO) {
                pictureRepository.getPictures(searchQuery)
            }

            val picture = pictures.randomOrNull()
                ?: throw Exception("No pictures matching your preferences were found.")

            val imageUrl = picture.largeImageURL
                ?: picture.webformatURL

            val request = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)
                .build()

            val result = withContext(Dispatchers.IO) {
                imageLoader.execute(request)
            }

            sourceBitmap = result.drawable?.toBitmap()
                ?: throw Exception("Unable to load picture.")

        } catch (e: Exception) {
            errorMessage = e.message ?: "Unable to load pictures."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(sourceBitmap) {
        val bitmap = sourceBitmap ?: return@LaunchedEffect

        val newTiles = mutableListOf<Bitmap>()

        for (row in 0 until rows) {
            for (column in 0 until columns) {
                val left = column * bitmap.width / columns
                val top = row * bitmap.height / rows
                val right = (column + 1) * bitmap.width / columns
                val bottom = (row + 1) * bitmap.height / rows

                newTiles.add(
                    Bitmap.createBitmap(
                        bitmap,
                        left,
                        top,
                        right - left,
                        bottom - top
                    )
                )
            }
        }

        tiles = newTiles
        order.clear()
        order.addAll(newTiles.indices.shuffled())

        selectedTile = -1
        completed = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Photo Puzzle",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF34313A)
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF4E5EC),
                contentColor = Color(0xFF34313A)
            )
        ) {
            Text("Back", fontSize = 22.sp)
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Pictures selected from caregiver preferences",
            fontSize = 19.sp,
            color = Color(0xFF34313A)
        )

        Spacer(Modifier.height(20.dp))

        when {
            loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = Color(0xFF81739B)
                )
                Text(
                    "Loading picture...",
                    fontSize = 22.sp,
                    color = Color(0xFF34313A)
                )
            }

            errorMessage != null -> {
                Text(
                    errorMessage!!,
                    fontSize = 20.sp,
                    color = Color(0xFF34313A)
                )

                Button(
                    onClick = { reloadKey++ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDCEBFA),
                        contentColor = Color(0xFF34313A)
                    )
                ) {
                    Text("Try Again", fontSize = 22.sp)
                }
            }

            completed -> {
                Text(
                    "Well done! Puzzle completed!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34313A)
                )

                Button(
                    onClick = {
                        order.clear()
                        order.addAll(tiles.indices.shuffled())
                        completed = false
                        selectedTile = -1
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE8DDF8),
                        contentColor = Color(0xFF34313A)
                    )
                ) {
                    Text("Play Again", fontSize = 22.sp)
                }
            }

            tiles.isNotEmpty() -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(columns.toFloat() / rows),
                    userScrollEnabled = false
                ) {
                    itemsIndexed(order) { index, tileIndex ->
                        Image(
                            bitmap = tiles[tileIndex].asImageBitmap(),
                            contentDescription = "Puzzle piece",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clickable {
                                    if (selectedTile == -1) {
                                        selectedTile = index
                                    } else {
                                        val first = order[selectedTile]
                                        order[selectedTile] = order[index]
                                        order[index] = first

                                        selectedTile = -1

                                        completed = order.indices.all {
                                            order[it] == it
                                        }
                                    }
                                }
                        )
                    }
                }

                Button(
                    onClick = {
                        order.clear()
                        order.addAll(tiles.indices.shuffled())
                        selectedTile = -1
                        completed = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF9E1D5),
                        contentColor = Color(0xFF34313A)
                    )
                ) {
                    Text("Shuffle", fontSize = 22.sp)
                }
            }
        }
    }
}
