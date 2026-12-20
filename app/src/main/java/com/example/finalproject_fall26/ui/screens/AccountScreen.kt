
package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.finalproject_fall26.data.model.Caregiver
import kotlinx.coroutines.launch

private val AccountBackground = Color(0xFFF5F2EA)
private val AccountText = Color(0xFF40364D)

@Composable
fun AccountScreen(
    caregiver: Caregiver,
    onBackClick: () -> Unit,
    onSaveClick: suspend (String, String, String) -> Result<Unit>
) {
    var name by remember(caregiver) {
        mutableStateOf(caregiver.name)
    }

    var relationship by remember(caregiver) {
        mutableStateOf(caregiver.relationship)
    }

    var homeDisplayName by remember(caregiver) {
        mutableStateOf(caregiver.homeDisplayName)
    }

    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AccountBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("← Back", color = AccountText)
        }

        Text(
            text = "Caregiver Account",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AccountText
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Caregiver Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = relationship,
            onValueChange = { relationship = it },
            label = { Text("Relationship") },
            placeholder = { Text("e.g. Daughter, Son, Spouse") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = homeDisplayName,
            onValueChange = { homeDisplayName = it },
            label = { Text("Home Display Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = caregiver.email,
            onValueChange = {},
            label = { Text("Email") },
            readOnly = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                scope.launch {
                    isSaving = true
                    message = ""

                    val result = onSaveClick(
                        name,
                        relationship,
                        homeDisplayName
                    )

                    message = if (result.isSuccess) {
                        "Account information updated."
                    } else {
                        "Unable to update account information."
                    }

                    isSaving = false
                }
            },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(if (isSaving) "Saving..." else "Save Changes")
        }

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(message, color = AccountText)
        }
    }
}
