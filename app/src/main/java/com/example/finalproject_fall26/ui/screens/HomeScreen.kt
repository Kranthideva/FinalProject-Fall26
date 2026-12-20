
package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

private val HomeBackground = Color(0xFFF5F2EA)
private val Lavender = Color(0xFFE8DDF8)
private val SoftBlue = Color(0xFFDCEBFA)
private val Peach = Color(0xFFF9E1D5)
private val SoftPink = Color(0xFFF4E5EC)
private val DarkText = Color(0xFF34313A)

@Composable
fun HomeScreen(
    homeDisplayName: String,
    onFamilyFriendsClick: () -> Unit,
    onCalmActivitiesClick: () -> Unit,
    onMyMusicClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Scaffold(
        containerColor = HomeBackground
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeBackground)
                .padding(paddingValues)
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (homeDisplayName.isNotBlank()) {
                            "Welcome, $homeDisplayName!"
                        } else {
                            "Hello!"
                        },
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Text(
                        text = "What would you like to do today?",
                        fontSize = 18.sp,
                        color = DarkText
                    )
                }

                Card(
                    modifier = Modifier
                        .size(58.dp)
                        .clickable { onSettingsClick() },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = SoftPink
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Caregiver Dashboard",
                            modifier = Modifier.size(30.dp),
                            tint = DarkText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            HomeFeatureCard(
                title = "Family & Friends",
                subtitle = "See your loved ones",
                icon = Icons.Default.Favorite,
                backgroundColor = Lavender,
                onClick = onFamilyFriendsClick
            )

            Spacer(modifier = Modifier.height(18.dp))

            HomeFeatureCard(
                title = "Calm Activities",
                subtitle = "Enjoy a fun activity",
                icon = Icons.Default.Extension,
                backgroundColor = SoftBlue,
                onClick = onCalmActivitiesClick
            )

            Spacer(modifier = Modifier.height(18.dp))

            HomeFeatureCard(
                title = "My Music",
                subtitle = "Listen to favourite songs",
                icon = Icons.Default.MusicNote,
                backgroundColor = Peach,
                onClick = onMyMusicClick
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Take your time. Enjoy your day!",
                fontSize = 17.sp,
                color = DarkText
            )
        }
    }
}

@Composable
private fun HomeFeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(145.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = DarkText
            )

            Spacer(modifier = Modifier.width(22.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Text(
                    text = subtitle,
                    fontSize = 17.sp,
                    color = DarkText
                )
            }
        }
    }
}
