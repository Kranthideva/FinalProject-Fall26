
package com.example.finalproject_fall26.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject_fall26.data.model.FamilyFriend
import com.example.finalproject_fall26.data.repository.FamilyFriendRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FamilyFriendsViewModel(
    private val repository: FamilyFriendRepository
) : ViewModel() {

    private val _familyFriends = MutableStateFlow<List<FamilyFriend>>(emptyList())
    val familyFriends: StateFlow<List<FamilyFriend>> =
        _familyFriends.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadFamilyFriends(caregiverUid: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                _familyFriends.value =
                    repository.getFamilyFriends(caregiverUid)
            } catch (e: Exception) {
                _error.value = e.message ?: "Unable to load family and friends"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
