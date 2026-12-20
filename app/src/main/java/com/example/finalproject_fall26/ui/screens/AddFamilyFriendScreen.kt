
package com.example.finalproject_fall26.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FormBackground = Color(0xFFF5F2EA)
private val FormLavender = Color(0xFFE8DDF8)
private val FormText = Color(0xFF40364D)

@Composable
fun AddFamilyFriendScreen(
    onBackClick: () -> Unit,
    onSaveClick: (
        name: String,
        relationship: String,
        pictureUri: Uri,
        audioUri: Uri?
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("") }
    var pictureUri by remember { mutableStateOf<Uri?>(null) }
    var audioUri by remember { mutableStateOf<Uri?>(null) }

    val picturePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        pictureUri = uri
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        audioUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FormBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Add Family or Friend",
            fontSize = 26.sp,
            color = FormText
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Person's name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = relationship,
            onValueChange = { relationship = it },
            label = { Text("Relationship (e.g. Daughter, Friend)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Photo",
            fontSize = 20.sp,
            color = FormText
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                picturePicker.launch(arrayOf("image/*"))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (pictureUri == null) {
                    "Choose Photo"
                } else {
                    "Photo Selected"
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Audio Greeting (Optional)",
            fontSize = 20.sp,
            color = FormText
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                audioPicker.launch(arrayOf("audio/*"))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (audioUri == null) {
                    "Choose Audio Greeting"
                } else {
                    "Audio Selected"
                }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBackClick,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    val selectedPicture = pictureUri
                    if (
                        name.isNotBlank() &&
                        relationship.isNotBlank() &&
                        selectedPicture != null
                    ) {
                        onSaveClick(
                            name.trim(),
                            relationship.trim(),
                            selectedPicture,
                            audioUri
                        )
                    }
                },
                enabled = name.isNotBlank() &&
                        relationship.isNotBlank() &&
                        pictureUri != null,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FormLavender,
                    contentColor = FormText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save")
            }
        }
    }
}
