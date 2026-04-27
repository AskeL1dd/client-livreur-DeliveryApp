package com.livreur.data.repository

import com.livreur.data.local.OrderDao
import com.livreur.data.local.RestaurantDao
import com.livreur.data.local.ReviewDao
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
    private val orderDao: OrderDao,
    private val reviewDao: ReviewDao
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

    override suspend fun getOrCreateGoogleUser(email: String, name: String, role: UserRole): User {
        val existingUser = userDao.getUserByEmail(email)
        if (existingUser != null) {
            _currentUser.value = existingUser
            return existingUser
        }

        val newUser = User(
            id = System.currentTimeMillis().toString(),
            name = name,
            username = email.substringBefore("@"),
            password = "",
            wilaya = "Algiers",
            phone = "",
            email = email,
            role = role,
            isVerified = role == UserRole.CLIENT
        )
        userDao.insertUser(newUser)
        _currentUser.value = newUser
        return newUser
    }

    override suspend fun logout() {
        _currentUser.value = null
        _currentOrder.value = null
        _cartItems.value = emptyList()
    }

    override suspend fun getRestaurants(): List<Restaurant> {
        val existingRestaurants = restaurantDao.getAllRestaurants().first()
        val existingById = existingRestaurants.associateBy { it.id }
        val seedRestaurants = getMockRestaurants()

        // Re-sync seeded restaurants while preserving any rating/review count
        // updated from real reviews.
        seedRestaurants.forEach { seedRestaurant ->
            val existing = existingById[seedRestaurant.id]
            val restaurantToSave = if (existing == null) {
                seedRestaurant
            } else {
                seedRestaurant.copy(
                    rating = existing.rating,
                    reviewCount = existing.reviewCount
                )
            }
            restaurantDao.insertRestaurant(restaurantToSave)
        }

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

    override suspend fun createOrder(
        restaurant: Restaurant,
        deliveryAddress: String,
        orderNote: String,
        deliveryNote: String
    ): String {
        val orderId = "ORD-${System.currentTimeMillis()}"
        val order = Order(
            id = orderId,
            clientId = _currentUser.value?.id ?: "unknown",
            courierId = null,
            restaurant = restaurant,
            items = _cartItems.value.toList(),
            total = _cartItems.value.sumOf { it.menuItem.price * it.quantity } + DELIVERY_FEE,
            status = OrderStatus.PENDING,
            deliveryAddress = deliveryAddress,
            orderNote = orderNote,
            deliveryNote = deliveryNote
        )
        orderDao.insertOrder(order)
        _currentOrder.value = order
        clearCart()
        return orderId
    }

    override fun getAllUsers(): Flow<List<User>> {
        return userDao.getAllUsers().distinctUntilChanged()
    }

    override fun getReviewForOrder(orderId: String): Flow<Review?> {
        return reviewDao.getReviewByOrderId(orderId).distinctUntilChanged()
    }

    override fun getReviewsForRestaurant(restaurantId: String): Flow<List<Review>> {
        return reviewDao.getReviewsForRestaurant(restaurantId).distinctUntilChanged()
    }

    override suspend fun submitReview(review: Review) {
        reviewDao.insertOrUpdateReview(review)
    }

    override suspend fun updateRestaurantRating(restaurantId: String) {
        val reviews = reviewDao.getReviewsForRestaurant(restaurantId).first()
        if (reviews.isEmpty()) return

        val averageRating = reviews.map { it.rating }.average()
        restaurantDao.updateRating(
            id = restaurantId,
            rating = averageRating,
            reviewCount = reviews.size
        )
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
            reviewCount = 1284,
            deliveryTime = "15-25 min",
            imageUrl = "lespecial",
            address = "12 Rue Didouche Mourad, Alger Centre, Alger",
            phone = "021 63 24 18",
            email = "contact@lespecial.dz",
            socialMedia = "@lespecialalger",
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
            reviewCount = 642,
            deliveryTime = "20-30 min",
            imageUrl = "mmahjouba",
            address = "8 Avenue Mohamed Belouizdad, El Hamma, Alger",
            phone = "0554 12 87 43",
            email = "mahjouba.elhamma@gmail.com",
            socialMedia = "@mahjouba_el_hamma",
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
            reviewCount = 511,
            deliveryTime = "18-30 min",
            imageUrl = "alger_pizza_house",
            address = "27 Rue Hassiba Ben Bouali, Sidi M'Hamed, Alger",
            phone = "023 45 91 10",
            email = "hello@algerpizzahouse.dz",
            socialMedia = "@algerpizzahouse",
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
            reviewCount = 733,
            deliveryTime = "20-35 min",
            imageUrl = "burger_factory",
            address = "5 Chemin Sfindja, El Biar, Alger",
            phone = "0560 77 14 29",
            email = "contact@burgerfactory.dz",
            socialMedia = "@burgerfactorydz",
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
            reviewCount = 459,
            deliveryTime = "25-40 min",
            imageUrl = "dar_tajine",
            address = "41 Route de la Corniche, Aïn Benian, Alger",
            phone = "021 30 88 57",
            email = "reservation@dartajine.dz",
            socialMedia = "@dar_tajine",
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
            reviewCount = 388,
            deliveryTime = "15-25 min",
            imageUrl = "sweet_oven",
            address = "19 Rue des Freres Ouadek, Kouba, Alger",
            phone = "0551 66 24 90",
            email = "bonjour@sweetoven.dz",
            socialMedia = "@sweetovencafe",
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
            reviewCount = 274,
            deliveryTime = "10-20 min",
            imageUrl = "fresh_cup",
            address = "3 Rue Ali Khodja, Hydra, Alger",
            phone = "023 54 22 11",
            email = "contact@freshcup.dz",
            socialMedia = "@freshcupalger",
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
            reviewCount = 605,
            deliveryTime = "18-28 min",
            imageUrl = "chicken_street",
            address = "14 Boulevard Colonel Amirouche, Bab Ezzouar, Alger",
            phone = "0561 09 34 78",
            email = "orders@chickenstreet.dz",
            socialMedia = "@chickenstreetdz",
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
            reviewCount = 347,
            deliveryTime = "20-30 min",
            imageUrl = "pasta_corner",
            address = "22 Rue des Trois Freres Bouadou, Dély Ibrahim, Alger",
            phone = "0557 80 19 66",
            email = "team@pastacorner.dz",
            socialMedia = "@pastacornerdz",
            categories = listOf("Meals", "Italian"),
            menuItems = listOf(
                MenuItem("m17", "Penne Arrabbiata", "Spicy tomato sauce and herbs", 760.0, "penne_arrabbiata"),
                MenuItem("m18", "Fettuccine Alfredo", "Creamy parmesan alfredo sauce", 820.0, "fettuccine_alfredo")
            )
        )
    )
}
