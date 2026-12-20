
package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DashboardBackground = Color(0xFFF5F2EA)
private val DashboardLavender = Color(0xFFE8DDF8)
private val DashboardBlue = Color(0xFFDCEBFA)
private val DashboardPeach = Color(0xFFF9E1D5)
private val DashboardPink = Color(0xFFF4E5EC)
private val DashboardText = Color(0xFF40364D)

@Composable
fun CaregiverDashboardScreen(
    onBackClick: () -> Unit,
    onFamilyFriendsClick: () -> Unit,
    onPreferencesClick: () -> Unit,
    onMusicClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DashboardBackground)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = DashboardText
                )
            }

            Text(
                text = "Caregiver Dashboard",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DashboardText
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Manage Your App",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = DashboardText
        )

        Spacer(modifier = Modifier.height(16.dp))

        DashboardCard(
            title = "Family & Friends",
            description = "Add and manage photos and greetings",
            backgroundColor = DashboardLavender,
            onClick = onFamilyFriendsClick
        )

        DashboardCard(
            title = "Preferences",
            description = "Manage picture and activity preferences",
            backgroundColor = DashboardBlue,
            onClick = onPreferencesClick
        )

        DashboardCard(
            title = "Music & Playlists",
            description = "Manage favourite music and playlists",
            backgroundColor = DashboardPeach,
            onClick = onMusicClick
        )

        DashboardCard(
            title = "Settings",
            description = "Manage application settings",
            backgroundColor = DashboardPink,
            onClick = onSettingsClick
        )

        DashboardCard(
            title = "Sign Out",
            description = "Sign out of your caregiver account",
            backgroundColor = DashboardPink,
            onClick = onLogoutClick
        )
    }
}

@Composable
private fun DashboardCard(
    title: String,
    description: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DashboardText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                fontSize = 16.sp,
                color = DashboardText
            )
        }
    }
}
