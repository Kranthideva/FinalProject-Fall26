package com.example.finalproject_fall26.data.model

data class PicturePreferences(
    val preferredCategories: List<String> = emptyList(),
    val selectedTags: List<String> = emptyList(),
    val updatedAt: Long = 0L
)