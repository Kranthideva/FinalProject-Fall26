
package com.example.finalproject_fall26

import android.os.Bundle
import android.util.Log
import android.net.Uri

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope

import com.example.finalproject_fall26.data.local.FamilyFriendDatabase
import com.example.finalproject_fall26.data.local.FamilyFriendFileManager
import com.example.finalproject_fall26.data.repository.FamilyFriendRepository
import com.example.finalproject_fall26.data.repository.AuthRepository
import com.example.finalproject_fall26.ui.navigation.SetupNavGraph
import com.example.finalproject_fall26.ui.theme.FinalProjectFall26Theme

import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get the currently signed-in caregiver
        val currentCaregiver = authRepository.getCurrentCaregiver()

        Log.d(
            "KINDEV_AUTH",
            "Current caregiver UID: ${currentCaregiver?.uid}"
        )

        Log.d(
            "KINDEV_AUTH",
            "Current caregiver email: ${currentCaregiver?.email}"
        )

        // Create the Room database
        val familyFriendDatabase =
            FamilyFriendDatabase.getDatabase(applicationContext)

        // Create the file manager for family/friend photos and audio
        val familyFriendFileManager =
            FamilyFriendFileManager(applicationContext)

        // Create the Family & Friends repository
        val familyFriendRepository = FamilyFriendRepository(
            familyFriendDatabase.familyFriendDao(),
            familyFriendFileManager
        )

        // Test that the Room repository can retrieve family/friend records
        lifecycleScope.launch {
            try {
                if (currentCaregiver != null) {

                    val familyFriends =
                        familyFriendRepository.getFamilyFriends(
                            currentCaregiver.uid
                        )

                    Log.d(
                        "KINDEV_FAMILY",
                        "Family members loaded: ${familyFriends.size}"
                    )

                    familyFriends.forEach { friend ->
                        Log.d(
                            "KINDEV_FAMILY",
                            "Name: ${friend.name}, Relationship: ${friend.relationship}"
                        )
                    }

                } else {
                    Log.d(
                        "KINDEV_FAMILY",
                        "No caregiver signed in. No family records loaded."
                    )
                }

            } catch (e: Exception) {
                Log.e(
                    "KINDEV_FAMILY",
                    "Error loading family members",
                    e
                )
            }
        }

        // Set up the application UI
        setContent {
            FinalProjectFall26Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        SetupNavGraph(
                            familyFriendRepository = familyFriendRepository,
                            caregiverUid = currentCaregiver?.uid
                        )
                    }
                }
            }
        }
    }
}