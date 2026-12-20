
package com.example.finalproject_fall26.ui.screens

import android.graphics.BitmapFactory
import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject_fall26.data.model.FamilyFriend
import java.io.File

private val FamilyBackground = Color(0xFFF5F2EA)
private val FamilyCardColor = Color(0xFFE8DDF8)
private val FamilyTextColor = Color(0xFF34313A)

@Composable
fun FamilyFriendsScreen(
    familyFriends: List<FamilyFriend>,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FamilyBackground)
            .padding(20.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Go back",
                    tint = FamilyTextColor
                )
            }

            Text(
                text = "Family & Friends",
                fontSize = 26.sp,
                color = FamilyTextColor
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (familyFriends.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Your family and friends will appear here.",
                    fontSize = 20.sp,
                    color = FamilyTextColor
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(
                    items = familyFriends,
                    key = { it.id }
                ) { friend ->
                    FamilyFriendCard(friend = friend)
                }
            }
        }
    }
}

@Composable
private fun FamilyFriendCard(
    friend: FamilyFriend
) {
    val bitmap = remember(friend.picturePath) {
        BitmapFactory.decodeFile(friend.picturePath)
    }

    var mediaPlayer by remember {
        mutableStateOf<MediaPlayer?>(null)
    }

    var isPlaying by remember {
        mutableStateOf(false)
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = FamilyCardColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "${friend.name}'s photo",
                    modifier = Modifier.size(110.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(
                            Color(0xFFF4E5EC),
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "No photo available",
                        modifier = Modifier.size(55.dp),
                        tint = FamilyTextColor
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(start = 20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = friend.name,
                    fontSize = 23.sp,
                    color = FamilyTextColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = friend.relationship,
                    fontSize = 18.sp,
                    color = FamilyTextColor
                )

                if (!friend.audioGreetingPath.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            if (isPlaying) {
                                mediaPlayer?.stop()
                                mediaPlayer?.release()
                                mediaPlayer = null
                                isPlaying = false
                            } else {
                                try {
                                    val player = MediaPlayer()

                                    player.setDataSource(
                                        friend.audioGreetingPath
                                    )

                                    player.setOnCompletionListener {
                                        it.release()
                                        mediaPlayer = null
                                        isPlaying = false
                                    }

                                    player.prepare()
                                    player.start()

                                    mediaPlayer = player
                                    isPlaying = true
                                } catch (e: Exception) {
                                    mediaPlayer?.release()
                                    mediaPlayer = null
                                    isPlaying = false
                                }
                            }
                        }
                    ) {
                        Text(
                            if (isPlaying) "Stop Greeting"
                            else "Play Greeting"
                        )
                    }
                }
            }
        }
    }
}
