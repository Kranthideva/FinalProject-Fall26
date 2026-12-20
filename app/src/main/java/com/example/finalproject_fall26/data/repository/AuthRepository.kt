
package com.example.finalproject_fall26.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val firebaseAuth = FirebaseAuth.getInstance()
    private val caregiverRepository = CaregiverRepository()

    suspend fun registerCaregiver(
        name: String,
        homeDisplayName: String,
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth
                .createUserWithEmailAndPassword(email.trim(), password)
                .await()

            val user = result.user
                ?: throw Exception("Registration failed")

            val saveResult = caregiverRepository.saveCaregiver(
                uid = user.uid,
                name = name,
                email = user.email ?: email,
                homeDisplayName = homeDisplayName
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
                .signInWithEmailAndPassword(email.trim(), password)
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
