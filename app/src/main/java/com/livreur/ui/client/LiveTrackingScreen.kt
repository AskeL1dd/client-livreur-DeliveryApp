package com.livreur.ui.client

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livreur.domain.model.OrderStatus

@Composable
fun LiveTrackingScreen(
    orderId: String,
    viewModel: ClientViewModel,
    onBack: () -> Unit,
    onRateExperience: (() -> Unit)? = null
) {
    val trackedOrderFlow = remember(orderId) { viewModel.observeOrder(orderId) }
    val order by trackedOrderFlow.collectAsState(initial = null)

    Box(modifier = Modifier.fillMaxSize()) {
        // Mock Map
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.tertiaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "LIVE TRACKING",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.3f)
            )
        }

        // Status Card
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            when (order?.status) {
                                OrderStatus.PENDING -> "Waiting for acceptance"
                                OrderStatus.ACCEPTED -> "Restaurant is preparing"
                                OrderStatus.PICKING_UP -> "Courier is at restaurant"
                                OrderStatus.DELIVERING -> "Courier is on the way"
                                OrderStatus.COMPLETED -> "Order Delivered"
                                else -> "Status Unknown"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Order #$orderId",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Estimated arrival: 25 mins",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            IconButton(onClick = {}) {
                                Icon(
                                    Icons.Default.Call,
                                    contentDescription = "Call",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                LinearProgressIndicator(
                    progress = when (order?.status) {
                        OrderStatus.PENDING -> 0.1f
                        OrderStatus.ACCEPTED -> 0.3f
                        OrderStatus.PICKING_UP -> 0.6f
                        OrderStatus.DELIVERING -> 0.8f
                        OrderStatus.COMPLETED -> 1.0f
                        else -> 0.0f
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Your OTP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            order?.otp ?: "----",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    if (order?.status == OrderStatus.COMPLETED) {
                        Button(
                            onClick = { onRateExperience?.invoke() ?: onBack() },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Rate your experience")
                        }
                    } else {
                        TextButton(
                            onClick = onBack,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                        ) {
                            Text("Dismiss", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
