package com.example.finalproject_fall26.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject_fall26.data.model.Song
import com.example.finalproject_fall26.data.repository.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MusicViewModel : ViewModel() {

    private val repository = MusicRepository()

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadSongs() {

        viewModelScope.launch {

            _isLoading.value = true
            _error.value = null

            try {
                _songs.value = repository.getSongs()
            } catch (e: Exception) {
                _error.value = e.message ?: "Unable to load songs"
            }

            _isLoading.value = false
        }
    }
}

