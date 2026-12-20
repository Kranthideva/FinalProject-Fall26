
package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PreferencesBackground = Color(0xFFF5F2EA)
private val PreferencesLavender = Color(0xFFE8DDF8)
private val PreferencesBlue = Color(0xFFDCEBFA)
private val PreferencesPeach = Color(0xFFF9E1D5)
private val PreferencesText = Color(0xFF40364D)

@Composable
fun PreferencesSettingsScreen(
    onBackClick: () -> Unit,
    onMusicPreferencesClick: () -> Unit,
    onPicturePreferencesClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PreferencesBackground)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Preferences & Settings",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = PreferencesText
        )

        Spacer(modifier = Modifier.height(24.dp))

        PreferenceCard(
            title = "Music Preferences",
            backgroundColor = PreferencesLavender,
            onClick = onMusicPreferencesClick
        )

        PreferenceCard(
            title = "Picture Preferences",
            backgroundColor = PreferencesBlue,
            onClick = onPicturePreferencesClick
        )

        /*PreferenceCard(
            title = "Account Settings",
            backgroundColor = PreferencesPeach
        )*/

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = PreferencesBlue,
                contentColor = PreferencesText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = "Back",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PreferenceCard(
    title: String,
    backgroundColor: Color,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clickable(
                enabled = onClick != null,
                onClick = { onClick?.invoke() }
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(20.dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = PreferencesText
        )
    }
}
