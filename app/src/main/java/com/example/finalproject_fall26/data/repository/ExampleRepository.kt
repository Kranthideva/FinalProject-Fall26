package com.example.finalproject_fall26.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.example.finalproject_fall26.data.remote.api.RetrofitInstance

/**
 * Example Repository structure.
 *
 * Repositories act as a single source of truth for data in the application, coordinating
 * between remote data sources (Retrofit REST API) and local/cloud databases (Firebase Firestore).
 *
 * Students will implement their own repository methods during Milestones 1 and 2:
 *
 * 1. API Requests (Milestone 1):
 *    - Use RetrofitInstance to make network calls to your approved REST API.
 *    - Example: val response = RetrofitInstance.apiService.getData()
 *
 * 2. Firestore Write Operations (Milestone 2):
 *    - Use FirebaseFirestore to save data to Firestore.
 *    - Example: FirebaseFirestore.getInstance().collection("items").add(itemData)
 *
 * 3. Firestore Read Operations (Milestone 2):
 *    - Use FirebaseFirestore to query or listen to data from Firestore.
 *    - Example: FirebaseFirestore.getInstance().collection("items").get()
 */
class ExampleRepository {
    // TODO: Implement API requests and Firestore operations for your approved project.
}
