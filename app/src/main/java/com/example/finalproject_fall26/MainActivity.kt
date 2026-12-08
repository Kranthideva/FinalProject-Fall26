/*
package com.example.finalproject_fall26

import android.os.Bundle
import android.util.Log
import android.net.Uri
import java.io.File

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.finalproject_fall26.data.local.FamilyFriendDatabase
import com.example.finalproject_fall26.data.model.MusicPreferences
import com.example.finalproject_fall26.data.model.PicturePreferences
import com.example.finalproject_fall26.data.model.FamilyFriend

import com.example.finalproject_fall26.data.local.FamilyFriendFileManager

import com.example.finalproject_fall26.data.repository.AuthRepository
import com.example.finalproject_fall26.data.repository.MusicRepository
import com.example.finalproject_fall26.data.repository.FavouriteSongRepository
import com.example.finalproject_fall26.data.repository.MusicPreferencesRepository
import com.example.finalproject_fall26.data.repository.PicturePreferencesRepository
import com.example.finalproject_fall26.data.repository.FamilyFriendRepository

import com.example.finalproject_fall26.ui.navigation.SetupNavGraph
import com.example.finalproject_fall26.ui.theme.FinalProjectFall26Theme

import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val authRepository = AuthRepository()
    private val musicRepository = MusicRepository()
    private val favouriteSongRepository = FavouriteSongRepository()
    private val musicPreferencesRepository = MusicPreferencesRepository()
    private val picturePreferencesRepository = PicturePreferencesRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. CHECK FIREBASE AUTHENTICATION


        val currentCaregiver = authRepository.getCurrentCaregiver()

        if (currentCaregiver != null) {
            Log.d("KINDEV_AUTH", "Caregiver logged in")
            Log.d("KINDEV_AUTH", "Email: ${currentCaregiver.email}")
        } else {
            Log.d("KINDEV_AUTH", "No caregiver logged in")
        }

        // 2. TEST JAMENDO API

        val musicTest =
            ViewModelProvider(this)[MusicTest::class.java]

        musicTest.testJamendo()

        // 3. TEST PIXABAY API

        val pictureTest =
            ViewModelProvider(this)[PictureTest::class.java]

        pictureTest.testPixabay()

        // 4. FIRESTORE AND ROOM TESTS

        if (currentCaregiver != null) {

            lifecycleScope.launch {

                Log.e(
                    "KINDEV_ROOM",
                    "ROOM TEST BLOCK STARTED"
                )


                // TEST 0: ROOM FAMILY & FRIENDS


                try {
                    Log.e(
                        "KINDEV_ROOM",
                        "Creating Room database"
                    )


                    val database = FamilyFriendDatabase.getDatabase(applicationContext)
                    //val fileManager = FamilyFriendFileManager(applicationContext)
                    Log.e(
                        "KINDEV_ROOM",
                        "Room database created successfully"
                    )


                    val familyFriendDao = database.familyFriendDao()
                    val familyFriendRepository =
                        FamilyFriendRepository(familyFriendDao, fileManager)

                    val caregiverUid = currentCaregiver.uid

                    Log.e(
                        "KINDEV_ROOM",
                        "Caregiver UID obtained"
                    )

                    // Insert test record
                    val testFriend = FamilyFriend(
                        caregiverUid = caregiverUid,
                        name = "Room Test Friend",
                        relationship = "Friend",
                        picturePath = "test_picture.jpg",
                        audioGreetingPath = null
                    )

                    familyFriendRepository.insertFamilyFriend(testFriend)

                    Log.e(
                        "KINDEV_ROOM",
                        "Family friend inserted successfully"
                    )

                    // Retrieve saved records
                    val friends = familyFriendRepository
                        .getFamilyFriends(caregiverUid)

                    Log.e(
                        "KINDEV_ROOM",
                        "Retrieved ${friends.size} family/friend records"
                    )

                    friends.forEach { friend ->
                        Log.d(
                            "KINDEV_ROOM",
                            "Retrieved: ${friend.name} | " +
                                    "${friend.relationship} | ID: ${friend.id}"
                        )
                    }

                    // Delete temporary test record
                    val savedTestFriend = friends.firstOrNull {
                        it.name == "Room Test Friend"
                    }

                    if (savedTestFriend != null) {
                        familyFriendRepository.deleteFamilyFriend(savedTestFriend)

                        Log.e(
                            "KINDEV_ROOM",
                            "Test record deleted successfully"
                        )
                    } else {
                        Log.e(
                            "KINDEV_ROOM",
                            "Test record was not found for deletion"
                        )
                    }

                } catch (e: Exception) {
                    Log.e(
                        "KINDEV_ROOM",
                        "Room test failed: ${e.message}",
                        e
                    )
                }

                // TEST 0.1: FAMILY & FRIENDS FILE STORAGE


                try {
                    Log.e(
                        "KINDEV_FILE",
                        "FILE STORAGE TEST STARTED"
                    )

                    val fileManager = FamilyFriendFileManager(
                        applicationContext
                    )

                    // Load sample photo from res/raw
                    val photoUri = Uri.parse(
                        "android.resource://$packageName/${R.raw.test_photo}"
                    )

                    // Load sample audio from res/raw
                    val audioUri = Uri.parse(
                        "android.resource://$packageName/${R.raw.test_greeting}"
                    )

                    // Copy photo into private app storage
                    val savedPicturePath =
                        fileManager.savePicture(photoUri)

                    Log.d(
                        "KINDEV_FILE",
                        "Photo saved: $savedPicturePath"
                    )

                    // Copy audio into private app storage
                    val savedAudioPath =
                        fileManager.saveAudio(audioUri)

                    Log.d(
                        "KINDEV_FILE",
                        "Audio saved: $savedAudioPath"
                    )

                    // Verify copied files
                    val pictureExists =
                        File(savedPicturePath).exists()

                    val audioExists =
                        File(savedAudioPath).exists()

                    Log.d(
                        "KINDEV_FILE",
                        "Photo exists: $pictureExists"
                    )

                    Log.d(
                        "KINDEV_FILE",
                        "Audio exists: $audioExists"
                    )

                    if (pictureExists && audioExists) {
                        Log.e(
                            "KINDEV_FILE",
                            "FILE STORAGE TEST PASSED"
                        )
                    } else {
                        Log.e(
                            "KINDEV_FILE",
                            "FILE STORAGE TEST FAILED"
                        )
                    }

                    // Delete temporary test files
                    fileManager.deleteFamilyFriendFiles(
                        savedPicturePath,
                        savedAudioPath
                    )

                    Log.d(
                        "KINDEV_FILE",
                        "Temporary test files deleted"
                    )

                    Log.d(
                        "KINDEV_FILE",
                        "Photo exists after deletion: ${File(savedPicturePath).exists()}"
                    )

                    Log.d(
                        "KINDEV_FILE",
                        "Audio exists after deletion: ${File(savedAudioPath).exists()}"
                    )

                } catch (e: Exception) {
                    Log.e(
                        "KINDEV_FILE",
                        "FILE STORAGE TEST FAILED: ${e.message}",
                        e
                    )
                }

                // TEST 1: MUSIC PREFERENCES


                val musicPreferences = MusicPreferences(
                    preferredGenres = listOf(
                        "Classical",
                        "Jazz",
                        "Folk"
                    ),
                    favouriteArtists = listOf(
                        "Artist One",
                        "Artist Two"
                    ),
                    preferredLanguage = "English"
                )

                val musicSaveResult =
                    musicPreferencesRepository.saveMusicPreferences(
                        musicPreferences
                    )

                if (musicSaveResult.isSuccess) {
                    Log.d(
                        "KINDEV_PREF",
                        "Music preferences saved successfully"
                    )
                } else {
                    Log.e(
                        "KINDEV_PREF",
                        "Music save failed: ${musicSaveResult.exceptionOrNull()?.message}"
                    )
                }

                val musicGetResult =
                    musicPreferencesRepository.getMusicPreferences()

                musicGetResult.onSuccess { preferences ->

                    Log.d(
                        "KINDEV_PREF",
                        "Preferred genres: ${preferences?.preferredGenres}"
                    )

                    Log.d(
                        "KINDEV_PREF",
                        "Favourite artists: ${preferences?.favouriteArtists}"
                    )

                    Log.d(
                        "KINDEV_PREF",
                        "Preferred language: ${preferences?.preferredLanguage}"
                    )

                    Log.d(
                        "KINDEV_PREF",
                        "Updated at: ${preferences?.updatedAt}"
                    )

                }.onFailure { error ->
                    Log.e(
                        "KINDEV_PREF",
                        "Music retrieval failed: ${error.message}"
                    )
                }

                // ==================================
                // TEST 2: PICTURE PREFERENCES
                // ==================================

                val picturePreferences = PicturePreferences(
                    preferredCategories = listOf(
                        "Animals",
                        "Flowers",
                        "Nature",
                        "Food"
                    ),
                    selectedTags = listOf(
                        "dogs",
                        "roses",
                        "mountains",
                        "apples"
                    )
                )

                val pictureSaveResult =
                    picturePreferencesRepository.savePicturePreferences(
                        picturePreferences
                    )

                if (pictureSaveResult.isSuccess) {
                    Log.d(
                        "KINDEV_PICTURE_PREF",
                        "Picture preferences saved successfully"
                    )
                } else {
                    Log.e(
                        "KINDEV_PICTURE_PREF",
                        "Picture save failed: ${pictureSaveResult.exceptionOrNull()?.message}"
                    )
                }

                val pictureGetResult =
                    picturePreferencesRepository.getPicturePreferences()

                pictureGetResult.onSuccess { preferences ->

                    Log.d(
                        "KINDEV_PICTURE_PREF",
                        "Preferred categories: ${preferences?.preferredCategories}"
                    )

                    Log.d(
                        "KINDEV_PICTURE_PREF",
                        "Selected tags: ${preferences?.selectedTags}"
                    )

                    Log.d(
                        "KINDEV_PICTURE_PREF",
                        "Updated at: ${preferences?.updatedAt}"
                    )

                }.onFailure { error ->
                    Log.e(
                        "KINDEV_PICTURE_PREF",
                        "Picture retrieval failed: ${error.message}"
                    )
                }

                // ==================================
                // TEST 3: FAVOURITE SONGS
                // ==================================

                try {

                    val songs = musicRepository.getSongs()
                    val firstSong = songs.firstOrNull()

                    if (firstSong != null) {

                        // Save favourite
                        val saveResult =
                            favouriteSongRepository.saveFavouriteSong(firstSong)

                        if (saveResult.isSuccess) {
                            Log.d(
                                "KINDEV_FAV",
                                "Song saved successfully: ${firstSong.id}"
                            )
                        } else {
                            Log.e(
                                "KINDEV_FAV",
                                "Song save failed: ${saveResult.exceptionOrNull()?.message}"
                            )
                        }

                        // Retrieve favourites
                        val getResult =
                            favouriteSongRepository.getFavouriteSongs()

                        getResult.onSuccess { favourites ->

                            Log.d(
                                "KINDEV_FAV",
                                "Favourite songs retrieved: ${favourites.size}"
                            )

                            favourites.forEach { song ->
                                Log.d(
                                    "KINDEV_FAV",
                                    "Favourite song: ${song.name}"
                                )
                            }
                        }

                        // Check favourite
                        val checkResult =
                            favouriteSongRepository.isFavourite(firstSong.id)

                        checkResult.onSuccess { isFavourite ->
                            Log.d(
                                "KINDEV_FAV",
                                "Is favourite: $isFavourite"
                            )
                        }

                        // Temporary removal test
                        val removeResult =
                            favouriteSongRepository.removeFavouriteSong(firstSong.id)

                        if (removeResult.isSuccess) {
                            Log.d(
                                "KINDEV_FAV",
                                "Favourite song removed successfully"
                            )
                        } else {
                            Log.e(
                                "KINDEV_FAV",
                                "Favourite removal failed: ${removeResult.exceptionOrNull()?.message}"
                            )
                        }

                        // Verify removal
                        val verifyResult =
                            favouriteSongRepository.isFavourite(firstSong.id)

                        verifyResult.onSuccess { isFavourite ->
                            Log.d(
                                "KINDEV_FAV",
                                "Favourite after removal: $isFavourite"
                            )
                        }

                    } else {
                        Log.e(
                            "KINDEV_FAV",
                            "No songs returned from Jamendo"
                        )
                    }

                } catch (e: Exception) {
                    Log.e(
                        "KINDEV_FAV",
                        "Favourite test failed: ${e.message}",
                        e
                    )
                }
            }
        }

        // --------------------------------
        // 5. JETPACK COMPOSE APPLICATION
        // --------------------------------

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
                        SetupNavGraph()
                    }
                }
            }
        }
    }
}
*/

package com.example.finalproject_fall26

import android.os.Bundle
import android.util.Log
import android.net.Uri
import java.io.File

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope

import com.example.finalproject_fall26.data.local.FamilyFriendDatabase
import com.example.finalproject_fall26.data.local.FamilyFriendFileManager

import com.example.finalproject_fall26.data.model.MusicPreferences
import com.example.finalproject_fall26.data.model.PicturePreferences
import com.example.finalproject_fall26.data.model.FamilyFriend

import com.example.finalproject_fall26.data.repository.AuthRepository
import com.example.finalproject_fall26.data.repository.MusicRepository
import com.example.finalproject_fall26.data.repository.FavouriteSongRepository
import com.example.finalproject_fall26.data.repository.MusicPreferencesRepository
import com.example.finalproject_fall26.data.repository.PicturePreferencesRepository
import com.example.finalproject_fall26.data.repository.FamilyFriendRepository

import com.example.finalproject_fall26.ui.navigation.SetupNavGraph
import com.example.finalproject_fall26.ui.theme.FinalProjectFall26Theme

import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val authRepository = AuthRepository()
    private val musicRepository = MusicRepository()
    private val favouriteSongRepository = FavouriteSongRepository()
    private val musicPreferencesRepository = MusicPreferencesRepository()
    private val picturePreferencesRepository = PicturePreferencesRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. CHECK FIREBASE AUTHENTICATION

        val currentCaregiver = authRepository.getCurrentCaregiver()

        if (currentCaregiver != null) {
            Log.d("KINDEV_AUTH", "Caregiver logged in")
            Log.d("KINDEV_AUTH", "Email: ${currentCaregiver.email}")
        } else {
            Log.d("KINDEV_AUTH", "No caregiver logged in")
        }

        // 2. TEST JAMENDO API

        val musicTest =
            ViewModelProvider(this)[MusicTest::class.java]

        musicTest.testJamendo()

        // 3. TEST PIXABAY API

        val pictureTest =
            ViewModelProvider(this)[PictureTest::class.java]

        pictureTest.testPixabay()

        // 4. FIRESTORE AND ROOM TESTS

        if (currentCaregiver != null) {

            lifecycleScope.launch {

                Log.e(
                    "KINDEV_ROOM",
                    "ROOM TEST BLOCK STARTED"
                )

                // Create FileManager ONCE.
                // Both Room and file storage tests can use it.

                val fileManager =
                    FamilyFriendFileManager(applicationContext)


                // TEST 0: ROOM FAMILY & FRIENDS


                try {

                    Log.e(
                        "KINDEV_ROOM",
                        "Creating Room database"
                    )

                    val database =
                        FamilyFriendDatabase.getDatabase(applicationContext)

                    Log.e(
                        "KINDEV_ROOM",
                        "Room database created successfully"
                    )

                    val familyFriendDao = database.familyFriendDao()

                    val familyFriendRepository =
                        FamilyFriendRepository(
                            familyFriendDao,
                            fileManager
                        )

                    val caregiverUid = currentCaregiver.uid


// TEST: INTEGRATED FAMILY & FRIENDS REPOSITORY

                    try {

                        Log.e(
                            "KINDEV_FAMILY",
                            "Integrated repository test started"
                        )

                        // Sample photo and audio URIs
                        val photoUri = Uri.parse(
                            "android.resource://$packageName/${R.raw.test_photo}"
                        )

                        val audioUri = Uri.parse(
                            "android.resource://$packageName/${R.raw.test_greeting}"
                        )

                        // Save photo, audio and family member details
                        val savedFriend = familyFriendRepository.addFamilyFriend(
                            caregiverUid = caregiverUid,
                            name = "Test Grandma",
                            relationship = "Grandmother",
                            pictureUri = photoUri,
                            audioUri = audioUri
                        )

                        Log.d(
                            "KINDEV_FAMILY",
                            "Family member saved: ${savedFriend.name}"
                        )

                        Log.d(
                            "KINDEV_FAMILY",
                            "Photo path: ${savedFriend.picturePath}"
                        )

                        Log.d(
                            "KINDEV_FAMILY",
                            "Audio path: ${savedFriend.audioGreetingPath}"
                        )

                        // Verify files exist
                        val photoExists = File(savedFriend.picturePath).exists()

                        val audioExists = savedFriend.audioGreetingPath
                            ?.let { File(it).exists() } ?: false

                        Log.d("KINDEV_FAMILY", "Photo exists: $photoExists")
                        Log.d("KINDEV_FAMILY", "Audio exists: $audioExists")

                        // Retrieve family member from Room
                        val retrievedFriend =
                            familyFriendRepository.getFamilyFriendById(
                                friendId = savedFriend.id,
                                caregiverUid = caregiverUid
                            )

                        Log.d(
                            "KINDEV_FAMILY",
                            "Retrieved from Room: ${retrievedFriend?.name}"
                        )

                        // Clean up test record and its files
                        if (retrievedFriend != null) {

                            familyFriendRepository.deleteFamilyFriend(retrievedFriend)

                            fileManager.deleteFamilyFriendFiles(
                                retrievedFriend.picturePath,
                                retrievedFriend.audioGreetingPath
                            )
                        }

                        Log.e(
                            "KINDEV_FAMILY",
                            "INTEGRATED REPOSITORY TEST COMPLETED"
                        )

                    } catch (e: Exception) {

                        Log.e(
                            "KINDEV_FAMILY",
                            "Integrated repository test failed: ${e.message}",
                            e
                        )
                    }


                    Log.e(
                        "KINDEV_ROOM",
                        "Caregiver UID obtained"
                    )

                    // Insert test record

                    val testFriend = FamilyFriend(
                        caregiverUid = caregiverUid,
                        name = "Room Test Friend",
                        relationship = "Friend",
                        picturePath = "test_picture.jpg",
                        audioGreetingPath = null
                    )

                    familyFriendRepository.insertFamilyFriend(testFriend)

                    Log.e(
                        "KINDEV_ROOM",
                        "Family friend inserted successfully"
                    )

                    // Retrieve saved records

                    val friends =
                        familyFriendRepository.getFamilyFriends(caregiverUid)

                    Log.e(
                        "KINDEV_ROOM",
                        "Retrieved ${friends.size} family/friend records"
                    )

                    friends.forEach { friend ->

                        Log.d(
                            "KINDEV_ROOM",
                            "Retrieved: ${friend.name} | " +
                                    "${friend.relationship} | ID: ${friend.id}"
                        )
                    }

                    // Delete temporary test record

                    val savedTestFriend = friends.firstOrNull {
                        it.name == "Room Test Friend"
                    }

                    if (savedTestFriend != null) {

                        familyFriendRepository.deleteFamilyFriend(
                            savedTestFriend
                        )

                        Log.e(
                            "KINDEV_ROOM",
                            "Test record deleted successfully"
                        )

                    } else {

                        Log.e(
                            "KINDEV_ROOM",
                            "Test record was not found for deletion"
                        )
                    }

                } catch (e: Exception) {

                    Log.e(
                        "KINDEV_ROOM",
                        "Room test failed: ${e.message}",
                        e
                    )
                }


                // TEST 0.1: FAMILY & FRIENDS FILE STORAGE


                try {

                    Log.e(
                        "KINDEV_FILE",
                        "FILE STORAGE TEST STARTED"
                    )

                    // FileManager was already created above.
                    // Do not create another one here.

                    // Load sample photo from res/raw

                    val photoUri = Uri.parse(
                        "android.resource://$packageName/${R.raw.test_photo}"
                    )

                    // Load sample audio from res/raw

                    val audioUri = Uri.parse(
                        "android.resource://$packageName/${R.raw.test_greeting}"
                    )

                    // Copy photo into private app storage

                    val savedPicturePath =
                        fileManager.savePicture(photoUri)

                    Log.d(
                        "KINDEV_FILE",
                        "Photo saved: $savedPicturePath"
                    )

                    // Copy audio into private app storage

                    val savedAudioPath =
                        fileManager.saveAudio(audioUri)

                    Log.d(
                        "KINDEV_FILE",
                        "Audio saved: $savedAudioPath"
                    )

                    // Verify copied files

                    val pictureExists =
                        File(savedPicturePath).exists()

                    val audioExists =
                        File(savedAudioPath).exists()

                    Log.d(
                        "KINDEV_FILE",
                        "Photo exists: $pictureExists"
                    )

                    Log.d(
                        "KINDEV_FILE",
                        "Audio exists: $audioExists"
                    )

                    if (pictureExists && audioExists) {

                        Log.e(
                            "KINDEV_FILE",
                            "FILE STORAGE TEST PASSED"
                        )

                    } else {

                        Log.e(
                            "KINDEV_FILE",
                            "FILE STORAGE TEST FAILED"
                        )
                    }

                    // Delete temporary test files

                    fileManager.deleteFamilyFriendFiles(
                        savedPicturePath,
                        savedAudioPath
                    )

                    Log.d(
                        "KINDEV_FILE",
                        "Temporary test files deleted"
                    )

                    Log.d(
                        "KINDEV_FILE",
                        "Photo exists after deletion: ${File(savedPicturePath).exists()}"
                    )

                    Log.d(
                        "KINDEV_FILE",
                        "Audio exists after deletion: ${File(savedAudioPath).exists()}"
                    )

                } catch (e: Exception) {

                    Log.e(
                        "KINDEV_FILE",
                        "FILE STORAGE TEST FAILED: ${e.message}",
                        e
                    )
                }


                // TEST 1: MUSIC PREFERENCES


                val musicPreferences = MusicPreferences(
                    preferredGenres = listOf(
                        "Classical",
                        "Jazz",
                        "Folk"
                    ),
                    favouriteArtists = listOf(
                        "Artist One",
                        "Artist Two"
                    ),
                    preferredLanguage = "English"
                )

                val musicSaveResult =
                    musicPreferencesRepository.saveMusicPreferences(
                        musicPreferences
                    )

                if (musicSaveResult.isSuccess) {

                    Log.d(
                        "KINDEV_PREF",
                        "Music preferences saved successfully"
                    )

                } else {

                    Log.e(
                        "KINDEV_PREF",
                        "Music save failed: ${musicSaveResult.exceptionOrNull()?.message}"
                    )
                }

                val musicGetResult =
                    musicPreferencesRepository.getMusicPreferences()

                musicGetResult.onSuccess { preferences ->

                    Log.d(
                        "KINDEV_PREF",
                        "Preferred genres: ${preferences?.preferredGenres}"
                    )

                    Log.d(
                        "KINDEV_PREF",
                        "Favourite artists: ${preferences?.favouriteArtists}"
                    )

                    Log.d(
                        "KINDEV_PREF",
                        "Preferred language: ${preferences?.preferredLanguage}"
                    )

                    Log.d(
                        "KINDEV_PREF",
                        "Updated at: ${preferences?.updatedAt}"
                    )

                }.onFailure { error ->

                    Log.e(
                        "KINDEV_PREF",
                        "Music retrieval failed: ${error.message}"
                    )
                }


                // TEST 2: PICTURE PREFERENCES


                val picturePreferences = PicturePreferences(
                    preferredCategories = listOf(
                        "Animals",
                        "Flowers",
                        "Nature",
                        "Food"
                    ),
                    selectedTags = listOf(
                        "dogs",
                        "roses",
                        "mountains",
                        "apples"
                    )
                )

                val pictureSaveResult =
                    picturePreferencesRepository.savePicturePreferences(
                        picturePreferences
                    )

                if (pictureSaveResult.isSuccess) {

                    Log.d(
                        "KINDEV_PICTURE_PREF",
                        "Picture preferences saved successfully"
                    )

                } else {

                    Log.e(
                        "KINDEV_PICTURE_PREF",
                        "Picture save failed: ${pictureSaveResult.exceptionOrNull()?.message}"
                    )
                }

                val pictureGetResult =
                    picturePreferencesRepository.getPicturePreferences()

                pictureGetResult.onSuccess { preferences ->

                    Log.d(
                        "KINDEV_PICTURE_PREF",
                        "Preferred categories: ${preferences?.preferredCategories}"
                    )

                    Log.d(
                        "KINDEV_PICTURE_PREF",
                        "Selected tags: ${preferences?.selectedTags}"
                    )

                    Log.d(
                        "KINDEV_PICTURE_PREF",
                        "Updated at: ${preferences?.updatedAt}"
                    )

                }.onFailure { error ->

                    Log.e(
                        "KINDEV_PICTURE_PREF",
                        "Picture retrieval failed: ${error.message}"
                    )
                }

                // TEST 3: FAVOURITE SONGS

                try {

                    val songs = musicRepository.getSongs()
                    val firstSong = songs.firstOrNull()

                    if (firstSong != null) {

                        // Save favourite

                        val saveResult =
                            favouriteSongRepository.saveFavouriteSong(firstSong)

                        if (saveResult.isSuccess) {

                            Log.d(
                                "KINDEV_FAV",
                                "Song saved successfully: ${firstSong.id}"
                            )

                        } else {

                            Log.e(
                                "KINDEV_FAV",
                                "Song save failed: ${saveResult.exceptionOrNull()?.message}"
                            )
                        }

                        // Retrieve favourites

                        val getResult =
                            favouriteSongRepository.getFavouriteSongs()

                        getResult.onSuccess { favourites ->

                            Log.d(
                                "KINDEV_FAV",
                                "Favourite songs retrieved: ${favourites.size}"
                            )

                            favourites.forEach { song ->

                                Log.d(
                                    "KINDEV_FAV",
                                    "Favourite song: ${song.name}"
                                )
                            }
                        }

                        // Check favourite

                        val checkResult =
                            favouriteSongRepository.isFavourite(firstSong.id)

                        checkResult.onSuccess { isFavourite ->

                            Log.d(
                                "KINDEV_FAV",
                                "Is favourite: $isFavourite"
                            )
                        }

                        // Temporary removal test

                        val removeResult =
                            favouriteSongRepository.removeFavouriteSong(firstSong.id)

                        if (removeResult.isSuccess) {

                            Log.d(
                                "KINDEV_FAV",
                                "Favourite song removed successfully"
                            )

                        } else {

                            Log.e(
                                "KINDEV_FAV",
                                "Favourite removal failed: ${removeResult.exceptionOrNull()?.message}"
                            )
                        }

                        // Verify removal

                        val verifyResult =
                            favouriteSongRepository.isFavourite(firstSong.id)

                        verifyResult.onSuccess { isFavourite ->

                            Log.d(
                                "KINDEV_FAV",
                                "Favourite after removal: $isFavourite"
                            )
                        }

                    } else {

                        Log.e(
                            "KINDEV_FAV",
                            "No songs returned from Jamendo"
                        )
                    }

                } catch (e: Exception) {

                    Log.e(
                        "KINDEV_FAV",
                        "Favourite test failed: ${e.message}",
                        e
                    )
                }
            }
        }


        // 5. JETPACK COMPOSE APPLICATION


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
                        SetupNavGraph()
                    }
                }
            }
        }
    }
}
