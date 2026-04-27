package com.livreur.ui.client

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.livreur.domain.model.MenuItem
import com.livreur.domain.model.Restaurant
import com.livreur.ui.components.LivreurButton
import com.livreur.ui.theme.LightGreenTint
import com.livreur.ui.theme.PrimaryGreen
import com.livreur.ui.theme.TextPrimary
import com.livreur.ui.theme.TextSecondary
import com.livreur.ui.theme.Warning
import com.livreur.ui.util.formatDa

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantDetailsScreen(
    restaurantId: String,
    viewModel: ClientViewModel,
    onBack: () -> Unit,
    onViewCart: () -> Unit,
    onRateReview: (String) -> Unit
) {
    val allRestaurants by viewModel.allRestaurants.collectAsState()
    val restaurant = allRestaurants.find { it.id == restaurantId } ?: return
    val cartItems by viewModel.cartItems.collectAsState()
    val cartConflict by viewModel.cartConflict.collectAsState()
    val orderHistory by viewModel.orderHistory.collectAsState()
    val reviewItemsFlow = remember(restaurantId) { viewModel.observeRestaurantReviewItems(restaurantId) }
    val reviewItems by reviewItemsFlow.collectAsState(initial = emptyList())
    val totalInCart = cartItems.sumOf { it.quantity }
    val eligibleOrder = remember(orderHistory, restaurantId) {
        viewModel.getOrderForRestaurant(restaurantId)
    }
    val eligibleReviewFlow = remember(eligibleOrder?.id) {
        eligibleOrder?.id?.let { orderId -> viewModel.observeReview(orderId) }
    }
    val existingEligibleReview by eligibleReviewFlow?.collectAsState(initial = null)
        ?: remember { mutableStateOf(null) }
    val currentCartRestaurantName = cartItems
        .firstOrNull()
        ?.let { viewModel.getRestaurantForMenuItem(it.menuItem)?.name }
        .orEmpty()

    cartConflict?.let { conflictingMenuItem ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissCartConflict() },
            title = { Text("Panier d'un autre restaurant") },
            text = {
                Text(
                    "Vous avez deja des articles de $currentCartRestaurantName. Vider le panier et commander ici ?"
                )
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissCartConflict() }) {
                    Text("Annuler")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmClearAndAdd(conflictingMenuItem) }
                ) {
                    Text("Vider et continuer")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (totalInCart > 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 24.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                ) {
                    LivreurButton(
                        text = "View Cart ($totalInCart items)",
                        onClick = onViewCart,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                RestaurantHeader(restaurant = restaurant, onBack = onBack)
            }

            item {
                ReviewsSection(
                    reviewItems = reviewItems,
                    canRate = eligibleOrder != null,
                    hasExistingReview = existingEligibleReview != null,
                    onRateClick = {
                        eligibleOrder?.let { order ->
                            onRateReview(order.id)
                        }
                    }
                )
            }

            item {
                Text(
                    "Explore Menu",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(restaurant.menuItems) { menuItem ->
                val quantity = cartItems.find { it.menuItem.id == menuItem.id }?.quantity ?: 0
                MenuItemRow(
                    menuItem = menuItem,
                    quantity = quantity,
                    onAdd = { viewModel.addToCart(menuItem) },
                    onRemove = { viewModel.removeFromCart(menuItem) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun ReviewsSection(
    reviewItems: List<RestaurantReviewItem>,
    canRate: Boolean,
    hasExistingReview: Boolean,
    onRateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Reviews",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (canRate) {
                TextButton(onClick = onRateClick) {
                    Text(if (hasExistingReview) "Edit Review" else "Rate")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (reviewItems.isEmpty()) {
            Text(
                "No reviews yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            reviewItems.forEach { reviewItem ->
                ReviewCard(reviewItem = reviewItem)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ReviewCard(reviewItem: RestaurantReviewItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {}
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reviewItem.authorName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(5) { index ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (index < reviewItem.review.rating) Color(0xFFFFB300)
                            else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (reviewItem.review.comment.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = reviewItem.review.comment,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun RestaurantHeader(restaurant: Restaurant, onBack: () -> Unit) {
    val context = LocalContext.current
    val imageRes = remember(restaurant.imageUrl) {
        context.resources.getIdentifier(restaurant.imageUrl, "drawable", context.packageName)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
    ) {
        if (imageRes != 0) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = restaurant.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
        )

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(16.dp)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                .size(40.dp)
        ) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Opens until 10 PM",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = restaurant.name,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFB300),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = " ${restaurant.rating} (${restaurant.reviewCount} reviews) • ${restaurant.categories.joinToString(", ")}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.95f),
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            RestaurantInfoRow(
                icon = Icons.Default.LocationOn,
                text = restaurant.address,
                contentDescription = "Address"
            )
            Spacer(modifier = Modifier.height(6.dp))
            RestaurantInfoRow(
                icon = Icons.Default.Phone,
                text = restaurant.phone,
                contentDescription = "Phone"
            )
            Spacer(modifier = Modifier.height(6.dp))
            RestaurantInfoRow(
                icon = Icons.Default.Email,
                text = restaurant.email,
                contentDescription = "Email"
            )
            Spacer(modifier = Modifier.height(6.dp))
            RestaurantInfoRow(
                icon = Icons.Default.Share,
                text = restaurant.socialMedia,
                contentDescription = "Social media"
            )
        }
    }
}

@Composable
private fun RestaurantInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    contentDescription: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.92f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MenuItemRow(
    menuItem: MenuItem,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    menuItem.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    menuItem.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    formatDa(menuItem.price),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            if (quantity == 0) {
                Surface(
                    onClick = onAdd,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(4.dp)
                ) {
                    IconButton(
                        onClick = onAdd,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        quantity.toString(),
                        fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Remove",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
