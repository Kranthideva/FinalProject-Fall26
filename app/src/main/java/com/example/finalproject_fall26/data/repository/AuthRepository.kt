
package com.example.finalproject_fall26.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val firebaseAuth = FirebaseAuth.getInstance()
    private val caregiverRepository = CaregiverRepository()

    suspend fun registerCaregiver(
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth
                .createUserWithEmailAndPassword(email, password)
                .await()

            val user = result.user
                ?: throw Exception("Registration failed")

            // Save caregiver profile in Firestore
            val saveResult = caregiverRepository.saveCaregiver(
                uid = user.uid,
                email = user.email ?: email
            )

            saveResult.getOrThrow()

            Result.success(user)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginCaregiver(
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth
                .signInWithEmailAndPassword(email, password)
                .await()

            val user = result.user
                ?: throw Exception("Login failed")

            Result.success(user)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCurrentCaregiver(): FirebaseUser? {
        return firebaseAuth.currentUser
    }

    fun logoutCaregiver() {
        firebaseAuth.signOut()
    }
}
