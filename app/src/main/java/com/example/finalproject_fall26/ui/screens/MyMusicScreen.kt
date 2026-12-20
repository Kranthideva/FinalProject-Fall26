
package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.background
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

private val HomeBackground = Color(0xFFF5F2EA)
private val SoftBlue = Color(0xFFDCEBFA)
private val SoftPink = Color(0xFFF4E5EC)
private val DarkText = Color(0xFF34313A)

@Composable
fun MyMusicScreen(
    onBackClick: () -> Unit,
    onPlayMusicClick: () -> Unit,
    onFavouritesClick: () -> Unit,
    onMusicGuessClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeBackground)
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "My Music",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Enjoy your favourite music.",
            fontSize = 20.sp,
            color = DarkText
        )

        Spacer(modifier = Modifier.height(36.dp))

        MusicButton(
            title = "Play Music",
            color = SoftBlue,
            onClick = onPlayMusicClick
        )

        Spacer(modifier = Modifier.height(22.dp))

        MusicButton(
            title = "My Favourite Songs",
            color = SoftPink,
            onClick = onFavouritesClick
        )

        Spacer(modifier = Modifier.height(22.dp))

        MusicButton(
            title = "Music Guessing Game",
            color = SoftBlue,
            onClick = onMusicGuessClick
        )

        Spacer(modifier = Modifier.height(22.dp))

        OutlinedButton(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = DarkText
            )
        ) {
            Text(
                "Back",
                fontSize = 22.sp,
                color = DarkText
            )
        }
    }
}

@Composable
private fun MusicButton(
    title: String,
    color: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = DarkText
        )
    ) {
        Text(
            text = title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
