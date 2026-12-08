package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.data.model.PicturePreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class PicturePreferencesRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getPreferencesDocument() =
        firestore.collection("caregivers")
            .document(
                auth.currentUser?.uid
                    ?: throw Exception("Caregiver not logged in")
            )
            .collection("preferences")
            .document("pictures")

    suspend fun savePicturePreferences(
        preferences: PicturePreferences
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

    suspend fun getPicturePreferences():
            Result<PicturePreferences?> {
        return try {
            val document = getPreferencesDocument()
                .get()
                .await()

            val preferences =
                document.toObject(PicturePreferences::class.java)

            Result.success(preferences)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}