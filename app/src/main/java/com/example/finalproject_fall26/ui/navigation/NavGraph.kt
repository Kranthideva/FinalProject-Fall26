
package com.example.finalproject_fall26.ui.navigation

import android.util.Log

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.finalproject_fall26.data.model.Caregiver
import com.example.finalproject_fall26.data.model.FamilyFriend

import com.example.finalproject_fall26.data.repository.AuthRepository
import com.example.finalproject_fall26.data.repository.CaregiverRepository
import com.example.finalproject_fall26.data.repository.FamilyFriendRepository
import com.example.finalproject_fall26.data.repository.FavouriteSongRepository
import com.example.finalproject_fall26.data.repository.PictureRepository
import com.example.finalproject_fall26.data.repository.PicturePreferencesRepository
import com.example.finalproject_fall26.data.repository.MusicRepository
import com.example.finalproject_fall26.data.repository.MusicPreferencesRepository

import com.example.finalproject_fall26.ui.screens.HomeScreen
import com.example.finalproject_fall26.ui.screens.FamilyFriendsScreen
import com.example.finalproject_fall26.ui.screens.CaregiverDashboardScreen
import com.example.finalproject_fall26.ui.screens.AddFamilyFriendScreen
import com.example.finalproject_fall26.ui.screens.ManageFamilyFriendsScreen
import com.example.finalproject_fall26.ui.screens.CalmActivitiesScreen
import com.example.finalproject_fall26.ui.screens.MyMusicScreen
import com.example.finalproject_fall26.ui.screens.FavouriteSongsScreen
import com.example.finalproject_fall26.ui.screens.MusicPlayerScreen
import com.example.finalproject_fall26.ui.screens.PreferencesSettingsScreen
import com.example.finalproject_fall26.ui.screens.PhotoPuzzleScreen
import com.example.finalproject_fall26.ui.screens.MatchPicturesScreen
import com.example.finalproject_fall26.ui.screens.MusicGuessGameScreen
import com.example.finalproject_fall26.ui.screens.SignInSignUpScreen
import com.example.finalproject_fall26.ui.screens.MusicPreferencesScreen
import com.example.finalproject_fall26.ui.screens.PicturePreferencesScreen
import com.example.finalproject_fall26.ui.screens.AccountScreen

import kotlinx.coroutines.launch


sealed class Screen(val route: String) {

    object SignInSignUp : Screen("sign_in_sign_up")
    object CaregiverDashboard : Screen("caregiver_dashboard")
    object Home : Screen("home")

    object MusicGuessGame : Screen("music_guess_game")

    object FamilyFriends : Screen("family_friends")
    object ManageFamilyFriends : Screen("manage_family_friends")
    object AddFamilyFriend : Screen("add_family_friend")

    object CalmActivities : Screen("calm_activities")
    object PhotoPuzzle : Screen("photo_puzzle")
    object MatchPictures : Screen("match_pictures")

    object MyMusic : Screen("my_music")
    object Settings : Screen("settings")

    object MusicPlayer : Screen("music_player")
    object FavouriteSongs : Screen("favourite_songs")
    object MusicPreferences : Screen("music_preferences")
    object PicturePreferences : Screen("picture_preferences")
    object Account : Screen("account")
}


@Composable
fun SetupNavGraph(
    familyFriendRepository: FamilyFriendRepository,
    caregiverUid: String?
) {

    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()

    val authRepository = remember {
        AuthRepository()
    }

    val caregiverRepository = remember {
        CaregiverRepository()
    }

    val favouriteSongRepository = remember {
        FavouriteSongRepository()
    }

    var activeCaregiverUid by remember {
        mutableStateOf(
            authRepository.getCurrentCaregiver()?.uid ?: caregiverUid
        )
    }

    var homeDisplayName by remember {
        mutableStateOf("")
    }

    val pictureRepository = remember {
        PictureRepository()
    }

    val picturePreferencesRepository = remember {
        PicturePreferencesRepository()
    }

    val musicRepository = remember {
        MusicRepository()
    }

    val musicPreferencesRepository = remember {
        MusicPreferencesRepository()
    }

    var familyFriendsRefreshKey by remember {
        mutableIntStateOf(0)
    }

    val startDestination = if (
        authRepository.getCurrentCaregiver() != null
    ) {
        Screen.Home.route
    } else {
        Screen.SignInSignUp.route
    }

    // LOAD HOME SCREEN NAME

    LaunchedEffect(activeCaregiverUid) {

        if (activeCaregiverUid != null) {

            caregiverRepository.getCaregiver(activeCaregiverUid!!)
                .onSuccess { caregiver ->
                    homeDisplayName = caregiver?.homeDisplayName ?: ""
                }

        } else {
            homeDisplayName = ""
        }
    }


    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // SIGN IN AND SIGN UP

        composable(Screen.SignInSignUp.route) {

            SignInSignUpScreen(

                onSignInClick = { email, password ->

                    coroutineScope.launch {

                        val result = authRepository.loginCaregiver(
                            email = email,
                            password = password
                        )

                        result.onSuccess { user ->

                            activeCaregiverUid = user.uid

                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.SignInSignUp.route) {
                                    inclusive = true
                                }
                            }
                        }

                        result.onFailure { error ->

                            Log.e(
                                "KINDEV_AUTH",
                                "Sign in failed",
                                error
                            )
                        }
                    }
                },

                onSignUpClick = { name, homeDisplayName, email, password ->

                    coroutineScope.launch {

                        val result = authRepository.registerCaregiver(
                            name = name,
                            homeDisplayName = homeDisplayName,
                            email = email,
                            password = password
                        )

                        result.onSuccess { user ->

                            activeCaregiverUid = user.uid

                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.SignInSignUp.route) {
                                    inclusive = true
                                }
                            }
                        }

                        result.onFailure { error ->

                            Log.e(
                                "KINDEV_AUTH",
                                "Sign up failed",
                                error
                            )
                        }
                    }
                }
            )
        }


        // HOME SCREEN

        composable(Screen.Home.route) {

            HomeScreen(
                homeDisplayName = homeDisplayName,

                onFamilyFriendsClick = {
                    navController.navigate(Screen.FamilyFriends.route)
                },

                onCalmActivitiesClick = {
                    navController.navigate(Screen.CalmActivities.route)
                },

                onMyMusicClick = {
                    navController.navigate(Screen.MyMusic.route)
                },

                onSettingsClick = {
                    navController.navigate(Screen.CaregiverDashboard.route)
                }
            )
        }


        // FAMILY AND FRIENDS

        composable(Screen.FamilyFriends.route) {

            var familyFriends by remember {
                mutableStateOf<List<FamilyFriend>>(emptyList())
            }

            var errorMessage by remember {
                mutableStateOf<String?>(null)
            }

            LaunchedEffect(activeCaregiverUid, familyFriendsRefreshKey) {

                if (activeCaregiverUid != null) {

                    try {
                        familyFriends =
                            familyFriendRepository.getFamilyFriends(activeCaregiverUid!!)

                        errorMessage = null

                    } catch (e: Exception) {

                        Log.e(
                            "KINDEV_FAMILY",
                            "Error loading family and friends",
                            e
                        )

                        errorMessage = "Unable to load family and friends."
                    }

                } else {
                    familyFriends = emptyList()
                    errorMessage = "Please sign in to view family and friends."
                }
            }

            if (errorMessage != null) {

                SimplePlaceholderScreen(
                    title = "Family & Friends",
                    message = errorMessage!!,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )

            } else {

                FamilyFriendsScreen(
                    familyFriends = familyFriends,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }


        // CAREGIVER DASHBOARD

        composable(Screen.CaregiverDashboard.route) {

            CaregiverDashboardScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                onFamilyFriendsClick = {
                    navController.navigate(Screen.ManageFamilyFriends.route)
                },

                onPreferencesClick = {
                    navController.navigate(Screen.Settings.route)
                },

                onMusicClick = {
                    navController.navigate(Screen.MyMusic.route)
                },

                onSettingsClick = {
                    navController.navigate(Screen.Account.route)
                },

                onLogoutClick = {

                    authRepository.logoutCaregiver()
                    activeCaregiverUid = null

                    navController.navigate(Screen.SignInSignUp.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }


        // CAREGIVER MANAGES FAMILY AND FRIENDS

        composable(Screen.ManageFamilyFriends.route) {

            var familyFriends by remember {
                mutableStateOf<List<FamilyFriend>>(emptyList())
            }

            var errorMessage by remember {
                mutableStateOf<String?>(null)
            }

            LaunchedEffect(activeCaregiverUid, familyFriendsRefreshKey) {

                if (activeCaregiverUid != null) {

                    try {
                        familyFriends =
                            familyFriendRepository.getFamilyFriends(activeCaregiverUid!!)

                        errorMessage = null

                    } catch (e: Exception) {

                        Log.e(
                            "KINDEV_FAMILY",
                            "Error loading caregiver family list",
                            e
                        )

                        errorMessage = "Unable to load family and friends."
                    }

                } else {
                    familyFriends = emptyList()
                    errorMessage = "Please sign in to manage family and friends."
                }
            }

            if (errorMessage != null) {

                SimplePlaceholderScreen(
                    title = "Manage Family & Friends",
                    message = errorMessage!!,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )

            } else {

                ManageFamilyFriendsScreen(
                    familyFriends = familyFriends,

                    onAddClick = {
                        navController.navigate(Screen.AddFamilyFriend.route)
                    },

                    onDeleteClick = { friend ->

                        if (activeCaregiverUid != null) {

                            coroutineScope.launch {

                                try {

                                    familyFriendRepository.deleteFamilyFriendById(
                                        friendId = friend.id,
                                        caregiverUid = activeCaregiverUid!!
                                    )

                                    Log.d(
                                        "KINDEV_FAMILY",
                                        "Family member deleted: ${friend.name}"
                                    )

                                    familyFriendsRefreshKey++

                                } catch (e: Exception) {

                                    Log.e(
                                        "KINDEV_FAMILY",
                                        "Failed to delete family member",
                                        e
                                    )
                                }
                            }
                        }
                    },

                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }


        // ADD FAMILY OR FRIEND

        composable(Screen.AddFamilyFriend.route) {

            AddFamilyFriendScreen(

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { name, relationship, pictureUri, audioUri ->

                    if (activeCaregiverUid != null) {

                        coroutineScope.launch {

                            try {

                                familyFriendRepository.addFamilyFriend(
                                    caregiverUid = activeCaregiverUid!!,
                                    name = name,
                                    relationship = relationship,
                                    pictureUri = pictureUri,
                                    audioUri = audioUri
                                )

                                Log.d(
                                    "KINDEV_FAMILY",
                                    "Family member saved successfully: $name"
                                )

                                familyFriendsRefreshKey++

                                navController.popBackStack()

                            } catch (e: Exception) {

                                Log.e(
                                    "KINDEV_FAMILY",
                                    "Failed to save family member",
                                    e
                                )
                            }
                        }

                    } else {

                        Log.e(
                            "KINDEV_FAMILY",
                            "Cannot save family member: caregiver not signed in"
                        )
                    }
                }
            )
        }


        // CALM ACTIVITIES

        composable(Screen.CalmActivities.route) {

            CalmActivitiesScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                onPhotoPuzzleClick = {
                    navController.navigate(Screen.PhotoPuzzle.route)
                },

                onMatchPicturesClick = {
                    navController.navigate(Screen.MatchPictures.route)
                }
            )
        }


        // PHOTO PUZZLE

        composable(Screen.PhotoPuzzle.route) {

            PhotoPuzzleScreen(
                pictureRepository = pictureRepository,
                picturePreferencesRepository = picturePreferencesRepository,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }


        // MATCH PICTURES

        composable(Screen.MatchPictures.route) {

            MatchPicturesScreen(
                pictureRepository = pictureRepository,
                picturePreferencesRepository = picturePreferencesRepository,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }


        // MY MUSIC

        composable(Screen.MyMusic.route) {

            MyMusicScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                onPlayMusicClick = {
                    navController.navigate(Screen.MusicPlayer.route)
                },

                onFavouritesClick = {
                    navController.navigate(Screen.FavouriteSongs.route)
                },

                onMusicGuessClick = {
                    navController.navigate(Screen.MusicGuessGame.route)
                }
            )
        }


        // MUSIC GUESSING GAME

        composable(Screen.MusicGuessGame.route) {

            MusicGuessGameScreen(
                musicRepository = musicRepository,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }


        // SETTINGS

        composable(Screen.Settings.route) {

            PreferencesSettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                onMusicPreferencesClick = {
                    navController.navigate(Screen.MusicPreferences.route)
                },

                onPicturePreferencesClick = {
                    navController.navigate(Screen.PicturePreferences.route)
                }
            )
        }


        // MUSIC PREFERENCES

        composable(Screen.MusicPreferences.route) {

            MusicPreferencesScreen(
                repository = musicPreferencesRepository,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }


        // PICTURE PREFERENCES

        composable(Screen.PicturePreferences.route) {

            PicturePreferencesScreen(
                repository = picturePreferencesRepository,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }


        // MUSIC PLAYER

        composable(Screen.MusicPlayer.route) {

            MusicPlayerScreen(
                musicRepository = musicRepository,
                preferencesRepository = musicPreferencesRepository,
                favouriteSongRepository = favouriteSongRepository,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }


        // FAVOURITE SONGS

        composable(Screen.FavouriteSongs.route) {

            FavouriteSongsScreen(
                repository = favouriteSongRepository,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }


        // ACCOUNT SCREEN

        composable(Screen.Account.route) {

            val uid = activeCaregiverUid

            var caregiver by remember(uid) {
                mutableStateOf<Caregiver?>(null)
            }

            var isLoading by remember(uid) {
                mutableStateOf(true)
            }

            var errorMessage by remember(uid) {
                mutableStateOf<String?>(null)
            }

            LaunchedEffect(uid) {

                if (uid != null) {

                    caregiverRepository.getCaregiver(uid)
                        .onSuccess { loadedCaregiver ->

                            caregiver = loadedCaregiver

                            if (loadedCaregiver == null) {
                                errorMessage = "Caregiver information not found."
                            }
                        }
                        .onFailure {
                            errorMessage = "Unable to load account information."
                        }

                } else {
                    errorMessage = "Please sign in to view your account."
                }

                isLoading = false
            }

            when {
                isLoading -> {

                    SimplePlaceholderScreen(
                        title = "Account",
                        message = "Loading account information...",
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }

                caregiver != null && uid != null -> {

                    AccountScreen(
                        caregiver = caregiver!!,

                        onBackClick = {
                            navController.popBackStack()
                        },

                        onSaveClick = { name, relationship, displayName ->

                            val result = caregiverRepository.updateCaregiver(
                                uid = uid,
                                name = name,
                                relationship = relationship,
                                homeDisplayName = displayName
                            )

                            if (result.isSuccess) {
                                homeDisplayName = displayName
                            }

                            result
                        }
                    )
                }

                else -> {

                    SimplePlaceholderScreen(
                        title = "Account",
                        message = errorMessage
                            ?: "Unable to load account information.",
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}


// SIMPLE PLACEHOLDER SCREEN

@Composable
fun SimplePlaceholderScreen(
    title: String,
    message: String,
    onBackClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = title,
            fontSize = 28.sp,
            color = Color(0xFF40364D)
        )

        Text(
            text = message,
            fontSize = 18.sp,
            color = Color(0xFF625A68),
            modifier = Modifier.padding(vertical = 20.dp)
        )

        Button(
            onClick = onBackClick
        ) {
            Text("Back")
        }
    }
}
