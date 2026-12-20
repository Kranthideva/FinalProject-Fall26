

package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SignInSignUpScreen(
    onSignInClick: (String, String) -> Unit,
    onSignUpClick: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var homeDisplayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F2EA))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isSignUp) "Create Account" else "Welcome",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF34313A)
        )

        Spacer(modifier = Modifier.height(28.dp))

        if (isSignUp) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = {
                    Text("Name", fontSize = 18.sp)
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 20.sp,
                    color = Color(0xFF34313A)
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = homeDisplayName,
                onValueChange = { homeDisplayName = it },
                label = {
                    Text("Home Screen Name", fontSize = 18.sp)
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 20.sp,
                    color = Color(0xFF34313A)
                )
            )

            Spacer(modifier = Modifier.height(18.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = {
                Text("Email", fontSize = 18.sp)
            },
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 20.sp,
                color = Color(0xFF34313A)
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = {
                Text("Password", fontSize = 18.sp)
            },
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 20.sp,
                color = Color(0xFF34313A)
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                if (isSignUp) {
                    onSignUpClick(name, homeDisplayName, email, password)
                } else {
                    onSignInClick(email, password)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFDCEBFA),
                contentColor = Color(0xFF34313A)
            )
        ) {
            Text(
                if (isSignUp) "Sign Up" else "Sign In",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = { isSignUp = !isSignUp }
        ) {
            Text(
                if (isSignUp) "Already have an account? Sign In"
                else "Create a new account",
                fontSize = 18.sp,
                color = Color(0xFF34313A)
            )
        }
    }
}
