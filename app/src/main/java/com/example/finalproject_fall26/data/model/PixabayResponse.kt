package com.example.finalproject_fall26.data.model

data class PixabayResponse(
    val total: Int,
    val totalHits: Int,
    val hits: List<Picture>
)

