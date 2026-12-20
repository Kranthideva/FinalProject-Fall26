
package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.data.model.Caregiver
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CaregiverRepository {

    private val firestore = FirebaseFirestore.getInstance()

    suspend fun saveCaregiver(
        uid: String,
        name: String,
        email: String,
        homeDisplayName: String,
        relationship: String = ""
    ): Result<Unit> {
        return try {
            val caregiver = Caregiver(
                uid = uid,
                name = name,
                relationship = relationship,
                email = email,
                homeDisplayName = homeDisplayName,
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

    suspend fun updateCaregiver(
        uid: String,
        name: String,
        relationship: String,
        homeDisplayName: String
    ): Result<Unit> {
        return try {
            firestore.collection("caregivers")
                .document(uid)
                .update(
                    mapOf(
                        "name" to name,
                        "relationship" to relationship,
                        "homeDisplayName" to homeDisplayName
                    )
                )
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
