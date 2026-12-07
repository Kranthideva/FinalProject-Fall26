package com.example.finalproject_fall26
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject_fall26.data.repository.MusicRepository
import kotlinx.coroutines.launch

class MusicTest : ViewModel() {

    private val repository = MusicRepository()

    fun testJamendo() {
        viewModelScope.launch {
            try {
                val songs = repository.getSongs()
                val commonEnglishWords = listOf(
                    "the", "and", "of", "a", "to", "in", "is", "it", "you", "that", "he", "was", "for", "on", "are", "with", "as", "I", "his", "they", "be", "at", "one", "have", "this", "from", "or", "had")
                val enlishSongs = songs.filter { song ->
                    val lyricsText = song.lyrics ?.lowercase()?: ""
                    lyricsText.length > 50 && commonEnglishWords.any{lyricsText.contains(it)}
                }


                Log.d("JAMENDO_TEST", "Total songs: ${songs.size}")

                enlishSongs.forEach { song ->
                    val preview = song.lyrics?.replace("\n", " ")?.take(60)

                    Log.d(
                        "JAMENDO_TEST",
                        "${song.name} - ${song.artist_name} | Lyrics: $preview" ,

                    )
                }

            } catch (e: Exception) {
                Log.e("JAMENDO_TEST", "Error: ${e.message}", e)
            }
        }
    }
}
