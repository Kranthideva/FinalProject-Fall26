
package com.example.finalproject_fall26.data.model

data class Song(
    val id: String = "",
    val name: String = "",
    val artist_name: String = "",
    val album_name: String? = null,
    val audio: String = "",
    val image: String? = null,
    val lyrics: String? = null,
    val musicinfo: MusicInfo? = null
)

data class MusicInfo(
    val lang: String? = null,
    val tags: MusicTags? = null
)

data class MusicTags(
    val genres: List<String> = emptyList()
)
