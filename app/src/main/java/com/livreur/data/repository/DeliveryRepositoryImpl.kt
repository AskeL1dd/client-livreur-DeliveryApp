package com.livreur.data.repository

import com.livreur.data.local.OrderDao
import com.livreur.data.local.RestaurantDao
import com.livreur.data.local.UserDao
import com.livreur.domain.model.*
import com.livreur.domain.repository.DeliveryRepository
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeliveryRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val restaurantDao: RestaurantDao,
    private val orderDao: OrderDao
) : DeliveryRepository {

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _currentOrder = MutableStateFlow<Order?>(null)
    override val currentOrder: StateFlow<Order?> = _currentOrder.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    override val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    companion object {
        const val DELIVERY_FEE = 150.0
    }

    override suspend fun login(role: UserRole, email: String, password: String): Boolean {
        // Demo login support
        if (email == "demo@example.com" && password == "password123") {
            val demoUser = User(
                id = "demo-id",
                name = "Demo User",
                username = "demouser",
                password = "password123",
                wilaya = "Algiers",
                phone = "0555555555",
                email = "demo@example.com",
                role = role,
                isVerified = true
            )
            _currentUser.value = demoUser
            return true
        }

        val user = userDao.getUserByEmail(email)
        return if (user != null && user.password == password && user.role == role) {
            _currentUser.value = user
            true
        } else {
            false
        }
    }

    override suspend fun signUp(user: User): Boolean {
        userDao.insertUser(user)
        _currentUser.value = user
        return true
    }

    override suspend fun logout() {
        _currentUser.value = null
        _currentOrder.value = null
        _cartItems.value = emptyList()
    }

    override suspend fun getRestaurants(): List<Restaurant> {
        val existing = restaurantDao.getAllRestaurants().first()
        val existingIds = existing.map { it.id }.toHashSet()
        val seedRestaurants = getMockRestaurants()

        // Keep previously stored restaurants and add any newly introduced seed entries.
        seedRestaurants
            .filterNot { restaurant -> existingIds.contains(restaurant.id) }
            .forEach { restaurantDao.insertRestaurant(it) }

        return restaurantDao.getAllRestaurants().first()
    }

    override suspend fun getRestaurantById(id: String): Restaurant? {
        return restaurantDao.getRestaurantById(id)
    }

    override fun addToCart(menuItem: MenuItem) {
        val currentList = _cartItems.value.toMutableList()
        val existingItem = currentList.find { it.menuItem.id == menuItem.id }
        if (existingItem != null) {
            val index = currentList.indexOf(existingItem)
            currentList[index] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            currentList.add(CartItem(menuItem, 1))
        }
        _cartItems.value = currentList
    }

    override fun removeFromCart(menuItem: MenuItem) {
        val currentList = _cartItems.value.toMutableList()
        val existingItem = currentList.find { it.menuItem.id == menuItem.id }
        if (existingItem != null) {
            val index = currentList.indexOf(existingItem)
            if (existingItem.quantity > 1) {
                currentList[index] = existingItem.copy(quantity = existingItem.quantity - 1)
            } else {
                currentList.removeAt(index)
            }
        }
        _cartItems.value = currentList
    }

    override fun clearCart() {
        _cartItems.value = emptyList()
    }

    override suspend fun createOrder(restaurant: Restaurant): String {
        val orderId = "ORD-${System.currentTimeMillis()}"
        val order = Order(
            id = orderId,
            clientId = _currentUser.value?.id ?: "unknown",
            courierId = null,
            restaurant = restaurant,
            items = _cartItems.value.toList(),
            total = _cartItems.value.sumOf { it.menuItem.price * it.quantity } + DELIVERY_FEE,
            status = OrderStatus.PENDING
        )
        orderDao.insertOrder(order)
        _currentOrder.value = order
        clearCart()
        return orderId
    }

    override suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        val order = orderDao.getOrderById(orderId)
        order?.let {
            val updated = it.copy(status = status)
            orderDao.updateOrder(updated)
            if (_currentOrder.value?.id == orderId) {
                _currentOrder.value = if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
                    null
                } else {
                    updated
                }
            }
        }
    }

    override fun getOrderById(orderId: String): Flow<Order?> {
        return orderDao.observeOrderById(orderId).distinctUntilChanged()
    }

    override fun getClientOrders(clientId: String): Flow<List<Order>> {
        return orderDao.getOrdersForClient(clientId)
    }

    override fun getAvailableOrders(): Flow<List<Order>> {
        return orderDao.getPendingOrders()
    }

    override fun getCourierOrders(courierId: String): Flow<List<Order>> {
        return orderDao.getOrdersForCourier(courierId)
    }

    override suspend fun acceptOrder(orderId: String, courierId: String) {
        val order = orderDao.getOrderById(orderId)
        order?.let {
            val updated = it.copy(courierId = courierId, status = OrderStatus.ACCEPTED)
            orderDao.updateOrder(updated)
            _currentOrder.value = updated
        }
    }

    override suspend fun verifyCourier(userId: String) {
        val user = userDao.getUserByEmail(_currentUser.value?.email ?: "")
        user?.let {
            val updated = it.copy(isVerified = true)
            userDao.updateUser(updated)
            _currentUser.value = updated
        }
    }

    private fun getMockRestaurants(): List<Restaurant> = listOf(
        Restaurant(
            id = "1",
            name = "Le Special",
            description = "Famous Algiers fast food, best sandwiches and pizzas",
            rating = 4.9,
            deliveryTime = "15-25 min",
            imageUrl = "lespecial",
            categories = listOf("Fast Food", "Pizza"),
            menuItems = listOf(
                MenuItem("m1", "Sandwich Special", "Beef, fries, cheese, special sauce", 450.0, "special_sandwich"),
                MenuItem("m2", "Pizza Carree", "Traditional Algerian square pizza", 100.0, "pizza_carree")
            )
        ),
        Restaurant(
            id = "2",
            name = "Mahjouba El Hamma",
            description = "Traditional Algerian Mahjouba and Msemmen",
            rating = 4.7,
            deliveryTime = "20-30 min",
            imageUrl = "mmahjouba",
            categories = listOf("Traditional", "Street Food"),
            menuItems = listOf(
                MenuItem("m3", "Mahjouba Classic", "Spicy onion and tomato filling", 60.0, "mahjouba"),
                MenuItem("m4", "Msemmen Honey", "Traditional pancake with honey", 80.0, "msemmen")
            )
        ),
        Restaurant(
            id = "3",
            name = "Alger Pizza House",
            description = "Stone baked pizza and family platters",
            rating = 4.6,
            deliveryTime = "18-30 min",
            imageUrl = "alger_pizza_house",
            categories = listOf("Pizza", "Meals"),
            menuItems = listOf(
                MenuItem("m5", "Pizza Margherita", "Tomato sauce, mozzarella, basil", 650.0, "pizza_margherita"),
                MenuItem("m6", "Pizza 4 Fromages", "Blend of four cheeses", 850.0, "pizza_4_cheese")
            )
        ),
        Restaurant(
            id = "4",
            name = "Burger Factory",
            description = "Loaded burgers and crispy fries",
            rating = 4.5,
            deliveryTime = "20-35 min",
            imageUrl = "burger_factory",
            categories = listOf("Burgers", "Fast Food"),
            menuItems = listOf(
                MenuItem("m7", "Classic Burger", "Beef, cheddar, lettuce, tomato", 720.0, "burger_classic"),
                MenuItem("m8", "Double Smash Burger", "Double patty with grilled onions", 980.0, "burger_double")
            )
        ),
        Restaurant(
            id = "5",
            name = "Dar Tajine",
            description = "Traditional meals and couscous specials",
            rating = 4.8,
            deliveryTime = "25-40 min",
            imageUrl = "dar_tajine",
            categories = listOf("Meals", "Traditional"),
            menuItems = listOf(
                MenuItem("m9", "Chicken Tajine", "Tender chicken in saffron sauce", 900.0, "tajine_chicken"),
                MenuItem("m10", "Royal Couscous", "Couscous with mixed meats and vegetables", 1100.0, "couscous_royal")
            )
        ),
        Restaurant(
            id = "6",
            name = "Sweet Oven",
            description = "Fresh bakery and pastry favorites",
            rating = 4.7,
            deliveryTime = "15-25 min",
            imageUrl = "sweet_oven",
            categories = listOf("Bakery", "Desserts"),
            menuItems = listOf(
                MenuItem("m11", "Croissant Butter", "Flaky butter croissant", 180.0, "croissant_butter"),
                MenuItem("m12", "Chocolate Eclair", "Classic eclair with dark chocolate topping", 260.0, "eclair_chocolate")
            )
        ),
        Restaurant(
            id = "7",
            name = "Fresh Cup",
            description = "Cold drinks, smoothies, and coffee",
            rating = 4.4,
            deliveryTime = "10-20 min",
            imageUrl = "fresh_cup",
            categories = listOf("Drinks", "Cafe"),
            menuItems = listOf(
                MenuItem("m13", "Mango Smoothie", "Fresh mango blended with yogurt", 350.0, "smoothie_mango"),
                MenuItem("m14", "Iced Latte", "Espresso with cold milk and ice", 320.0, "latte_iced")
            )
        ),
        Restaurant(
            id = "8",
            name = "Chicken Street",
            description = "Fried and grilled chicken combos",
            rating = 4.3,
            deliveryTime = "18-28 min",
            imageUrl = "chicken_street",
            categories = listOf("Meals", "Fast Food"),
            menuItems = listOf(
                MenuItem("m15", "Crispy Chicken Box", "Fried chicken with fries and sauce", 780.0, "chicken_crispy"),
                MenuItem("m16", "Grilled Chicken Plate", "Half grilled chicken with rice", 890.0, "chicken_grilled")
            )
        ),
        Restaurant(
            id = "9",
            name = "Pasta Corner",
            description = "Italian pasta bowls and sauces",
            rating = 4.6,
            deliveryTime = "20-30 min",
            imageUrl = "pasta_corner",
            categories = listOf("Meals", "Italian"),
            menuItems = listOf(
                MenuItem("m17", "Penne Arrabbiata", "Spicy tomato sauce and herbs", 760.0, "penne_arrabbiata"),
                MenuItem("m18", "Fettuccine Alfredo", "Creamy parmesan alfredo sauce", 820.0, "fettuccine_alfredo")
            )
        )
    )
}
