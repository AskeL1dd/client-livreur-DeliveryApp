package com.livreur.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.livreur.domain.model.UserRole
import com.livreur.ui.components.LivreurButton
import com.livreur.ui.components.LivreurTextField

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    role: UserRole,
    onBack: () -> Unit,
    onSignUpSuccess: (String) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var wilaya by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Join Livra",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (role == UserRole.CLIENT) 
                    "Join as a Client to order food" 
                else 
                    "Join as a Courier to start earning",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            LivreurTextField(
                value = name,
                onValueChange = { name = it },
                label = "Full Name",
                placeholder = "Ahmed Benali"
            )

            Spacer(modifier = Modifier.height(16.dp))

            LivreurTextField(
                value = username,
                onValueChange = { username = it },
                label = "Username",
                placeholder = "ahmed_benali"
            )

            Spacer(modifier = Modifier.height(16.dp))

            LivreurTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email Address",
                placeholder = "ahmed@example.com",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LivreurTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                placeholder = "********",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LivreurTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Phone Number",
                placeholder = "0555 123 456",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LivreurTextField(
                value = wilaya,
                onValueChange = { wilaya = it },
                label = "Wilaya",
                placeholder = "Algiers"
            )

            if (role == UserRole.COURIER) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Note: As a courier, you will need to verify your documents after registration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                LivreurButton(
                    text = "Register",
                    onClick = {
                        viewModel.signUp(
                            role, name, username, email, password, phone, wilaya, onSignUpSuccess
                        )
                    },
                    enabled = name.isNotEmpty() && username.isNotEmpty() && email.contains("@") && password.length >= 6 && phone.length >= 10 && wilaya.isNotEmpty()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Already have an account? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onBack) {
                    Text(
                        "Log In",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
