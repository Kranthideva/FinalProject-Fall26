
package com.example.finalproject_fall26.ui.screens

import android.graphics.BitmapFactory
import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject_fall26.data.model.FamilyFriend

@Composable
fun ManageFamilyFriendsScreen(
    familyFriends: List<FamilyFriend>,
    onAddClick: () -> Unit,
    onDeleteClick: (FamilyFriend) -> Unit,
    onBackClick: () -> Unit
) {
    val backgroundColor = Color(0xFFF5F2EA)
    val cardColor = Color(0xFFE8DDF8)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Manage Family & Friends",
            fontSize = 26.sp,
            color = Color(0xFF333333)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onAddClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF8C78AD)
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Family or Friend", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (familyFriends.isEmpty()) {
            Text(
                text = "No family members or friends added yet.",
                fontSize = 18.sp,
                color = Color.DarkGray
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = familyFriends,
                    key = { it.id }
                ) { friend ->

                    var mediaPlayer by remember(friend.id) {
                        mutableStateOf<MediaPlayer?>(null)
                    }

                    var isPlaying by remember(friend.id) {
                        mutableStateOf(false)
                    }

                    DisposableEffect(friend.id) {
                        onDispose {
                            mediaPlayer?.release()
                            mediaPlayer = null
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = cardColor
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val bitmap = remember(friend.picturePath) {
                                BitmapFactory.decodeFile(friend.picturePath)
                            }

                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = friend.name,
                                    modifier = Modifier.size(75.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = friend.name,
                                    fontSize = 20.sp,
                                    color = Color.DarkGray
                                )

                                Text(
                                    text = friend.relationship,
                                    fontSize = 16.sp,
                                    color = Color.DarkGray
                                )

                                if (!friend.audioGreetingPath.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))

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
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF8C78AD)
                                        )
                                    ) {
                                        Text(
                                            if (isPlaying) "Stop Greeting"
                                            else "Play Greeting"
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    onDeleteClick(friend)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete ${friend.name}",
                                    tint = Color(0xFF8B4F58)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back", fontSize = 18.sp)
        }
    }
}
