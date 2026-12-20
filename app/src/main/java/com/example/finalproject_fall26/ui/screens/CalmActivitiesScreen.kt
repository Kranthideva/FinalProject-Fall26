
package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

private val HomeBackground = Color(0xFFF5F2EA)
private val SoftBlue = Color(0xFFDCEBFA)
private val Peach = Color(0xFFF9E1D5)
private val DarkText = Color(0xFF34313A)

@Composable
fun CalmActivitiesScreen(
    onBackClick: () -> Unit,
    onPhotoPuzzleClick: () -> Unit,
    onMatchPicturesClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeBackground)
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Calm Activities",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Choose an activity.",
            fontSize = 20.sp,
            color = DarkText
        )

        Spacer(modifier = Modifier.height(36.dp))

        ActivityButton(
            title = "Photo Puzzle",
            color = SoftBlue,
            onClick = onPhotoPuzzleClick
        )

        Spacer(modifier = Modifier.height(22.dp))

        ActivityButton(
            title = "Match Pictures",
            color = Peach,
            onClick = onMatchPicturesClick
        )

        Spacer(modifier = Modifier.height(32.dp))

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
                text = "Back",
                fontSize = 22.sp,
                color = DarkText
            )
        }
    }
}

@Composable
private fun ActivityButton(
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
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp
        )
    ) {
        Text(
            text = title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
    }
}
