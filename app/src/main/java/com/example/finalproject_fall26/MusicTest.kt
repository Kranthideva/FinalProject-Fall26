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

                Log.d("JAMENDO_TEST", "Total songs: ${songs.size}")

                songs.forEach { song ->
                    Log.d(
                        "JAMENDO_TEST",
                        "${song.name} - ${song.artist_name}"
                    )
                }

            } catch (e: Exception) {
                Log.e("JAMENDO_TEST", "Error: ${e.message}", e)
            }
        }
    }
}
