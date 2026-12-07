package com.example.finalproject_fall26.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Example ViewModel structure.
 *
 * Responsibilities of a ViewModel:
 * - Hold and manage UI-related state in a lifecycle-conscious way (surviving configuration changes like rotation).
 * - Communicate with Repositories to fetch data from REST APIs and Firebase Firestore asynchronously using Kotlin Coroutines.
 * - Expose UI state to Compose screens using StateFlow / SharedFlow.
 *
 * Students will create their own ViewModels for their specific project features.
 */
class ExampleViewModel : ViewModel() {
    private val _uiState = MutableStateFlow("Welcome to Final Project Starter")
    val uiState: StateFlow<String> = _uiState.asStateFlow()

    // TODO: Add methods to invoke repository calls and update _uiState.
}
