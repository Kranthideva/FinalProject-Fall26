
package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.data.model.Caregiver
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CaregiverRepository {

    private val firestore = FirebaseFirestore.getInstance()

    suspend fun saveCaregiver(
        uid: String,
        email: String
    ): Result<Unit> {
        return try {
            val caregiver = Caregiver(
                uid = uid,
                email = email,
                createdAt = System.currentTimeMillis()
            )

            firestore.collection("caregivers")
                .document(uid)
                .set(caregiver)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCaregiver(
        uid: String
    ): Result<Caregiver?> {
        return try {
            val document = firestore.collection("caregivers")
                .document(uid)
                .get()
                .await()

            val caregiver = document.toObject(Caregiver::class.java)

            Result.success(caregiver)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
