package mw.unima.safespace.ui.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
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
fun CreateAccountScreen(onCreated: () -> Unit, onLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Student") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    AuthScaffold {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Create Account", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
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
                        .clickable { selectedRole = "Student" },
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
                        .clickable { selectedRole = "Landlord" },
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
            AppTextField(name, { name = it; errorMessage = null }, "Full Name", leadingIcon = Icons.Filled.Person)
            Spacer(Modifier.height(12.dp))
            AppTextField(email, { email = it; errorMessage = null }, "Email", leadingIcon = Icons.Filled.Email, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(12.dp))
            AppTextField(phone, { phone = it; errorMessage = null }, "Phone Number", leadingIcon = Icons.Filled.Phone, keyboardType = KeyboardType.Phone)
            Spacer(Modifier.height(12.dp))
            AppTextField(pw, { pw = it; errorMessage = null }, "Password", leadingIcon = Icons.Filled.Lock, isPassword = true)
            Spacer(Modifier.height(12.dp))
            AppTextField(confirm, { confirm = it; errorMessage = null }, "Confirm Password", leadingIcon = Icons.Filled.Lock, isPassword = true)
            Spacer(Modifier.height(24.dp))

            PrimaryButton(
                text = "Create Account ($selectedRole)",
                onClick = {
                    val cleanEmail = email.trim()
                    val fullName = if (name.isNotBlank()) name else "UNIMA User"
                    val phoneNumber = if (phone.isNotBlank()) phone else "+265 888 123 456"

                    if (cleanEmail.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                        errorMessage = "Please enter a valid email address."
                        return@PrimaryButton
                    }
                    if (pw.isNotBlank() && pw != confirm) {
                        errorMessage = "Passwords do not match."
                        return@PrimaryButton
                    }

                    FirebaseRepository.signUp(
                        name = fullName,
                        email = if (cleanEmail.isNotBlank()) cleanEmail else "student@unima.ac.mw",
                        phone = phoneNumber,
                        pw = if (pw.isNotBlank()) pw else "123456",
                        role = selectedRole,
                        onSuccess = {},
                        onError = {}
                    )

                    onCreated()
                }
            )

            Spacer(Modifier.height(16.dp))
            Row {
                Text("Already have an account? ", fontSize = 13.sp, color = AppColors.TextMuted)
                Text("Login", fontSize = 13.sp, color = AppColors.Brown, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onLogin))
            }
        }
    }
}
