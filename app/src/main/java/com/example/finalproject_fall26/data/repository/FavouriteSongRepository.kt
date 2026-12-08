
package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.data.model.FavouriteSong
import com.example.finalproject_fall26.data.model.Song
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FavouriteSongRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getCollection() =
        firestore.collection("caregivers")
            .document(
                auth.currentUser?.uid
                    ?: throw Exception("User not logged in")
            )
            .collection("favouriteSongs")

    // 1. Save a favourite song
    suspend fun saveFavouriteSong(song: Song): Result<String> {
        return try {
            val favouriteSong = FavouriteSong(
                id = song.id,
                name = song.name,
                artist_name = song.artist_name,
                album_name = song.album_name,
                audio = song.audio,
                image = song.image,
                lyrics = song.lyrics,
                savedAt = System.currentTimeMillis()
            )

            getCollection()
                .document(song.id)
                .set(favouriteSong)
                .await()

            Result.success(song.id)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 2. Retrieve all favourite songs
    suspend fun getFavouriteSongs(): Result<List<FavouriteSong>> {
        return try {
            val snapshot = getCollection()
                .get()
                .await()

            val songs = snapshot.toObjects(FavouriteSong::class.java)

            Result.success(songs)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 3. Check whether a song is already a favourite
    suspend fun isFavourite(songId: String): Result<Boolean> {
        return try {
            val document = getCollection()
                .document(songId)
                .get()
                .await()

            Result.success(document.exists())

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 4. Remove a favourite song
    suspend fun removeFavouriteSong(songId: String): Result<Unit> {
        return try {
            getCollection()
                .document(songId)
                .delete()
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
