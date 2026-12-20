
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
import com.example.finalproject_fall26.data.model.PicturePreferences
import com.example.finalproject_fall26.data.repository.PicturePreferencesRepository
import kotlinx.coroutines.launch

private val PicturePreferencesBackground = Color(0xFFF5F2EA)
private val PicturePreferencesLavender = Color(0xFFE8DDF8)
private val PicturePreferencesBlue = Color(0xFFDCEBFA)
private val PicturePreferencesText = Color(0xFF40364D)

private val pictureCategories = listOf(
    "Animals",
    "Flowers",
    "Nature",
    "Food",
    "Places",
    "Family",
    "Vehicles",
    "Everyday Objects"
)

private val pictureTags = listOf(
    "Dogs",
    "Cats",
    "Birds",
    "Roses",
    "Trees",
    "Mountains",
    "Beaches",
    "Fruits",
    "Vegetables",
    "Cars",
    "Houses",
    "Gardens"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PicturePreferencesScreen(
    repository: PicturePreferencesRepository,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var selectedCategories by remember {
        mutableStateOf(setOf<String>())
    }

    var selectedTags by remember {
        mutableStateOf(setOf<String>())
    }

    var message by remember {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        isLoading = true

        repository.getPicturePreferences().onSuccess { preferences ->
            preferences?.let {
                selectedCategories = it.preferredCategories.toSet()
                selectedTags = it.selectedTags.toSet()
            }
        }.onFailure {
            message = "Unable to load picture preferences."
        }

        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PicturePreferencesBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Picture Preferences",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = PicturePreferencesText
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Preferred Picture Categories",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = PicturePreferencesText
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            pictureCategories.forEach { category ->
                FilterChip(
                    selected = category in selectedCategories,
                    onClick = {
                        selectedCategories =
                            if (category in selectedCategories) {
                                selectedCategories - category
                            } else {
                                selectedCategories + category
                            }
                    },
                    label = {
                        Text(category, fontSize = 16.sp)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PicturePreferencesLavender,
                        selectedLabelColor = PicturePreferencesText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Select Picture Tags",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = PicturePreferencesText
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            pictureTags.forEach { tag ->
                FilterChip(
                    selected = tag in selectedTags,
                    onClick = {
                        selectedTags =
                            if (tag in selectedTags) {
                                selectedTags - tag
                            } else {
                                selectedTags + tag
                            }
                    },
                    label = {
                        Text(tag, fontSize = 16.sp)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PicturePreferencesBlue,
                        selectedLabelColor = PicturePreferencesText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    isLoading = true
                    message = ""

                    val preferences = PicturePreferences(
                        preferredCategories = selectedCategories.toList(),
                        selectedTags = selectedTags.toList()
                    )

                    repository.savePicturePreferences(preferences)
                        .onSuccess {
                            message = "Picture preferences saved successfully."
                        }
                        .onFailure {
                            message = "Unable to save picture preferences."
                        }

                    isLoading = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PicturePreferencesLavender,
                contentColor = PicturePreferencesText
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
                color = PicturePreferencesText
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
                containerColor = PicturePreferencesBlue,
                contentColor = PicturePreferencesText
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
