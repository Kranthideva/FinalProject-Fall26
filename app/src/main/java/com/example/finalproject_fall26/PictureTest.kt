package com.example.finalproject_fall26
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject_fall26.data.repository.PictureRepository
import kotlinx.coroutines.launch

class PictureTest : ViewModel() {

    private val repository = PictureRepository()

    fun testPixabay() {
        viewModelScope.launch {
            try {
                val pictures = repository.getPictures("flowers")

                Log.d("PIXABAY_TEST", "Total pictures: ${pictures.size}")

                pictures.forEach { picture ->
                    Log.d(
                        "PIXABAY_TEST",
                        "${picture.tags} - ${picture.webformatURL}"
                    )
                }

            } catch (e: Exception) {
                Log.e("PIXABAY_TEST", "Error: ${e.message}", e)
            }
        }
    }
}
