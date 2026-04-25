package com.livreur.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.livreur.domain.model.Order
import com.livreur.domain.model.OrderStatus
import com.livreur.ui.client.ClientViewModel
import com.livreur.ui.courier.CourierViewModel
import com.livreur.ui.theme.Error
import com.livreur.ui.theme.PrimaryGreen
import com.livreur.ui.theme.Success
import com.livreur.ui.theme.TextSecondary
import com.livreur.ui.theme.Warning
import com.livreur.ui.util.formatDa
import com.livreur.ui.util.formatOrderDateFromId

@Composable
fun ClientOrderHistoryScreen(
    viewModel: ClientViewModel,
    onBack: () -> Unit
) {
    val orders by viewModel.orderHistory.collectAsState()
    OrderHistoryScaffold(
        title = "Order History",
        orders = orders,
        emptyMessage = "No orders yet. Place your first order to see it here.",
        trailingValue = { order -> formatDa(order.total) },
        onBack = onBack
    )
}

@Composable
fun CourierDeliveryHistoryScreen(
    viewModel: CourierViewModel,
    onBack: () -> Unit
) {
    val completedDeliveries by viewModel.completedDeliveries.collectAsState()
    OrderHistoryScaffold(
        title = "Completed Deliveries",
        orders = completedDeliveries,
        emptyMessage = "No completed deliveries yet.",
        trailingValue = { order -> formatDa(order.total * 0.15) },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrderHistoryScaffold(
    title: String,
    orders: List<Order>,
    emptyMessage: String,
    trailingValue: (Order) -> String,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (orders.isEmpty()) {
            EmptyHistoryState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                message = emptyMessage
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Text(
                            text = "${orders.size} order(s) in your timeline",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                items(orders) { order ->
                    HistoryCard(
                        order = order,
                        trailingValue = trailingValue(order)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryState(
    modifier: Modifier,
    message: String
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(52.dp)
            )
            Text(
                text = message,
                modifier = Modifier.padding(top = 12.dp, start = 24.dp, end = 24.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun HistoryCard(
    order: Order,
    trailingValue: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    order.restaurant.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    formatOrderDateFromId(order.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    order.id,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    trailingValue,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryGreen,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(order.status)
            }
        }
    }
}

@Composable
private fun StatusBadge(status: OrderStatus) {
    val containerColor = when (status) {
        OrderStatus.COMPLETED -> Success.copy(alpha = 0.12f)
        OrderStatus.CANCELLED -> Error.copy(alpha = 0.12f)
        else -> Warning.copy(alpha = 0.12f)
    }
    val contentColor = when (status) {
        OrderStatus.COMPLETED -> Success
        OrderStatus.CANCELLED -> Error
        else -> Warning
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(24.dp)
    ) {
        val displayStatus = status.name.lowercase().replace('_', ' ').replaceFirstChar { it.titlecase() }
        Text(
            text = displayStatus,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Bold
        )
    }
}
