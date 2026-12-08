
package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.data.model.MusicPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class MusicPreferencesRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Get the current caregiver's preferences document
    private fun getPreferencesDocument() =
        firestore.collection("caregivers")
            .document(
                auth.currentUser?.uid
                    ?: throw Exception("Caregiver not logged in")
            )
            .collection("preferences")
            .document("music")

    // 1. Save or update music preferences
    suspend fun saveMusicPreferences(
        preferences: MusicPreferences
    ): Result<Unit> {

        return try {

            val updatedPreferences = preferences.copy(
                updatedAt = System.currentTimeMillis()
            )

            getPreferencesDocument()
                .set(updatedPreferences)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 2. Retrieve music preferences
    suspend fun getMusicPreferences(): Result<MusicPreferences?> {

        return try {

            val document = getPreferencesDocument()
                .get()
                .await()

            val preferences =
                document.toObject(MusicPreferences::class.java)

            Result.success(preferences)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
