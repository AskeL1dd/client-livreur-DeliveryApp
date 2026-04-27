package com.livreur.ui.client

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.livreur.ui.components.LivreurButton
import com.livreur.ui.components.LivreurTextField

@Composable
fun RatingScreen(
    viewModel: ClientViewModel,
    orderId: String,
    onFinish: () -> Unit
) {
    val reviewFlow = remember(orderId) { viewModel.observeReview(orderId) }
    val orderFlow = remember(orderId) { viewModel.observeOrder(orderId) }
    val existingReview by reviewFlow.collectAsState(initial = null)
    val order by orderFlow.collectAsState(initial = null)
    var rating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }

    LaunchedEffect(
        orderId,
        existingReview?.orderId,
        existingReview?.rating,
        existingReview?.comment
    ) {
        rating = existingReview?.rating ?: 0
        comment = existingReview?.comment.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Rate your experience",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = "How was the food and the delivery for order #$orderId?",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, start = 20.dp, end = 20.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in 1..5) {
                val isSelected = i <= rating
                Icon(
                    imageVector = if (isSelected) Icons.Default.Star else Icons.Outlined.Star,
                    contentDescription = null,
                    tint = if (isSelected) Color(0xFFFFB000) else MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { rating = i }
                        .shadow(if (isSelected) 8.dp else 0.dp, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        LivreurTextField(
            value = comment,
            onValueChange = { comment = it },
            label = "Leave a comment (Optional)",
            placeholder = "Tell us what you liked or what could be better..."
        )

        Spacer(modifier = Modifier.height(56.dp))

        LivreurButton(
            text = if (existingReview == null) "Submit Review" else "Update Review",
            onClick = {
                val restaurantId = order?.restaurant?.id ?: return@LivreurButton
                viewModel.submitReview(
                    orderId = orderId,
                    restaurantId = restaurantId,
                    rating = rating,
                    comment = comment,
                    onSuccess = onFinish
                )
            },
            enabled = rating > 0 && order != null
        )
        
        TextButton(
            onClick = onFinish,
            modifier = Modifier.padding(top = 16.dp),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
        ) {
            Text("Skip", style = MaterialTheme.typography.labelLarge)
        }
    }
}
