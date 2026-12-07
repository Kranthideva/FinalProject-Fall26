package com.example.finalproject_fall26.data.model

data class Picture(
    val id: Int,
    val tags: String,
    val previewURL: String,
    val webformatURL: String,
    val largeImageURL: String?
)
