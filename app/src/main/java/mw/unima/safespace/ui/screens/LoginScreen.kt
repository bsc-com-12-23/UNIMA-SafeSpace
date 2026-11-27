package mw.unima.safespace.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.unima.safespace.data.FirebaseRepository
import mw.unima.safespace.ui.components.*
import mw.unima.safespace.ui.theme.AppColors

@Composable
fun LoginScreen(onLogin: () -> Unit, onCreateAccount: () -> Unit) {
    var id by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Student") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var resetMessage by remember { mutableStateOf<String?>(null) }
    var isResetSuccess by remember { mutableStateOf(false) }

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = { Text("Forgot Password", fontWeight = FontWeight.SemiBold, fontSize = 16.sp) },
            text = {
                Column {
                    Text(
                        "Enter your registered email address to receive a password reset link.",
                        fontSize = 13.sp,
                        color = AppColors.TextDark
                    )
                    Spacer(Modifier.height(12.dp))
                    AppTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it; resetMessage = null },
                        placeholder = "Email Address",
                        leadingIcon = Icons.Filled.Email,
                        keyboardType = KeyboardType.Email
                    )
                    if (resetMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = resetMessage!!,
                            color = if (isResetSuccess) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (resetEmail.isBlank()) {
                        resetMessage = "Please enter your email address."
                        isResetSuccess = false
                        return@TextButton
                    }
                    FirebaseRepository.sendPasswordResetEmail(
                        email = resetEmail,
                        onSuccess = {
                            isResetSuccess = true
                            resetMessage = "Password reset link sent! Check your email inbox."
                        },
                        onError = { err ->
                            isResetSuccess = false
                            resetMessage = err
                        }
                    )
                }) {
                    Text("Send Reset Link", color = AppColors.Brown, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    Text("Close", color = Color.Gray)
                }
            }
        )
    }

    AuthScaffold {
        Text("Login", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(16.dp))

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppColors.Field)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selectedRole == "Student") AppColors.Brown else Color.Transparent)
                    .clickable { selectedRole = "Student"; errorMessage = null },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Student",
                    color = if (selectedRole == "Student") Color.White else AppColors.TextDark,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selectedRole == "Landlord") AppColors.Brown else Color.Transparent)
                    .clickable { selectedRole = "Landlord"; errorMessage = null },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Landlord",
                    color = if (selectedRole == "Landlord") Color.White else AppColors.TextDark,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        AppTextField(id, { id = it; errorMessage = null }, "Email", leadingIcon = Icons.Filled.Person, keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(14.dp))
        AppTextField(pw, { pw = it; errorMessage = null }, "Password", leadingIcon = Icons.Filled.Lock, isPassword = true)
        Spacer(Modifier.height(22.dp))

        PrimaryButton(
            text = "Login as $selectedRole",
            onClick = {
                if (id.isBlank()) {
                    errorMessage = "Please enter your email."
                    return@PrimaryButton
                }
                if (pw.isBlank()) {
                    errorMessage = "Please enter your password."
                    return@PrimaryButton
                }

                FirebaseRepository.login(
                    email = id.trim(),
                    pw = pw,
                    selectedRole = selectedRole,
                    onSuccess = { onLogin() },
                    onError = { err -> errorMessage = err }
                )
            }
        )

        TextButton(onClick = {
            resetEmail = id.trim()
            resetMessage = null
            isResetSuccess = false
            showForgotPasswordDialog = true
        }) {
            Text("Forgot password?", color = AppColors.Brown, fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), color = AppColors.Divider)
            Text("  OR  ", fontSize = 11.sp, color = AppColors.TextMuted)
            HorizontalDivider(Modifier.weight(1f), color = AppColors.Divider)
        }
        Spacer(Modifier.height(16.dp))
        OutlineButton("Create an account", onClick = onCreateAccount)
        Spacer(Modifier.weight(1f))
        Row {
            Text("Don't have an account? ", fontSize = 13.sp, color = AppColors.TextMuted)
            Text("Sign up", fontSize = 13.sp, color = AppColors.Brown, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onCreateAccount))
        }
    }
}
