package com.livreur.ui.courier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.livreur.ui.components.LivreurButton
import com.livreur.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourierVerificationScreen(
    viewModel: CourierViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Courier Verification") },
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
        ) {
            Text(
                "Upload Documents",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                "We need to verify your identity before you can start delivering.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            DocumentUploadCard(title = "ID Card / Passport", description = "Upload a clear photo of your ID")
            Spacer(modifier = Modifier.height(16.dp))
            DocumentUploadCard(title = "Driving License", description = "Upload your valid license")
            Spacer(modifier = Modifier.height(16.dp))
            DocumentUploadCard(title = "Vehicle Registration", description = "Upload proof of vehicle ownership")

            Spacer(modifier = Modifier.weight(1f))

            LivreurButton(
                text = "Submit for Review",
                onClick = { 
                    viewModel.verifyCourier {
                        onSuccess()
                    }
                }
            )
        }
    }
}

@Composable
fun DocumentUploadCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(LightGreenTint, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Upload", tint = PrimaryGreen)
            }
        }
    }
}

@Composable
fun VerificationPendingScreen(onFinish: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Info,
            contentDescription = null,
            tint = Warning,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "Verification Pending",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Text(
            "Your documents are under review. This usually takes 24-48 hours.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(modifier = Modifier.height(48.dp))
        LivreurButton(text = "Okay, I'll wait", onClick = onFinish)
    }
}
