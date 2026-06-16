package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.CartItem
import com.example.data.model.MenuCategory
import com.example.data.model.MenuItem
import com.example.data.model.Order
import com.example.data.model.PriceOption
import com.example.data.repository.OrderRepository
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class CafeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = OrderRepository(db.orderDao())

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, CartItem::class.java)
    private val jsonAdapter: JsonAdapter<List<CartItem>> = moshi.adapter(listType)

    // Flow of all orders in the Database
    val allOrders: StateFlow<List<Order>> = repository.allOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current Customer Shopping Cart Flow
    private val _cartState = MutableStateFlow<List<CartItem>>(emptyList())
    val cartState: StateFlow<List<CartItem>> = _cartState.asStateFlow()

    // Tracking the Customer's own current order reference ID
    private val _trackedOrderId = MutableStateFlow<String?>(null)
    val trackedOrderId: StateFlow<String?> = _trackedOrderId.asStateFlow()

    // Sound manager placeholder or simple active notification management
    private val _activeOwnerNotifications = MutableStateFlow<List<Order>>(emptyList())
    val activeOwnerNotifications: StateFlow<List<Order>> = _activeOwnerNotifications.asStateFlow()

    init {
        // Automatically monitor orders for new items that haven't notified the owner yet
        viewModelScope.launch {
            allOrders.collect { orders ->
                val newPendingOrders = orders.filter { it.status == "Pending" && !it.isOwnerNotified }
                _activeOwnerNotifications.value = newPendingOrders
            }
        }
    }

    // Comprehensive Menu Items List matching the attached PDF Menu pages
    val menuItems: List<MenuItem> = listOf(
        // === VEG PIZZA ===
        MenuItem(
            id = "vp_margarita",
            name = "Margarita Pizza",
            category = MenuCategory.VEG_PIZZA,
            description = "Traditional freshly-made crust baked with an aromatic, slow-simmered tomato base and premium whole-milk mozzarella cheese.",
            priceOptions = listOf(PriceOption("Small", 109.0), PriceOption("Medium", 189.0), PriceOption("Large", 309.0))
        ),
        MenuItem(
            id = "vp_elite",
            name = "VEG Elite Pizza",
            category = MenuCategory.VEG_PIZZA,
            description = "Crispy garden crust loaded with sweet crunch onions, ripe tomatoes, and thick-sliced fresh bell pepper bell capsicums.",
            priceOptions = listOf(PriceOption("Small", 139.0), PriceOption("Medium", 239.0), PriceOption("Large", 359.0))
        ),
        MenuItem(
            id = "vp_spicy",
            name = "VEG Spicy Pizza",
            category = MenuCategory.VEG_PIZZA,
            description = "Spicy base recipe elevated with double toppings of fresh red garden tomatoes, diced onion, and sizzling green raw chillies.",
            priceOptions = listOf(PriceOption("Small", 139.0), PriceOption("Medium", 239.0), PriceOption("Large", 359.0))
        ),
        MenuItem(
            id = "vp_garden_fresh",
            name = "Garden Fresh Pizza",
            category = MenuCategory.VEG_PIZZA,
            description = "Loaded with succulent sweet corn kernels, robust green capsicums, spicy jalapeños, onions, and red ripe tomatoes.",
            priceOptions = listOf(PriceOption("Small", 139.0), PriceOption("Medium", 259.0), PriceOption("Large", 409.0))
        ),
        MenuItem(
            id = "vp_veg_feast",
            name = "Vegetarian Feast Pizza",
            category = MenuCategory.VEG_PIZZA,
            description = "The ultimate vegetarian indulgence: savory farm mushrooms, black brined olives, fiery jalapeños, green chillies, peppers, and onions.",
            priceOptions = listOf(PriceOption("Small", 159.0), PriceOption("Medium", 259.0), PriceOption("Large", 409.0))
        ),
        MenuItem(
            id = "vp_paneer",
            name = "Paneer Tikka Pizza",
            category = MenuCategory.VEG_PIZZA,
            description = "Infused with rich tandoori-marinated cottage cheese (paneer cubes), golden onions, ripened tomatoes, and spicy chillies.",
            priceOptions = listOf(PriceOption("Small", 159.0), PriceOption("Medium", 259.0), PriceOption("Large", 409.0))
        ),

        // === NON-VEG PIZZA ===
        MenuItem(
            id = "nvp_tikka",
            name = "Chicken Tikka Pizza",
            category = MenuCategory.NON_VEG_PIZZA,
            description = "Fiery pieces of traditional chicken tikka, slow-baked on soft hand-stretched crust with minced onions and green chillies.",
            priceOptions = listOf(PriceOption("Small", 159.0), PriceOption("Medium", 259.0), PriceOption("Large", 409.0))
        ),
        MenuItem(
            id = "nvp_hawaiian",
            name = "Hawaiian Chicken Pizza",
            category = MenuCategory.NON_VEG_PIZZA,
            description = "A classic sweet and savory fusion: peri-peri glazed fire chicken, zesty sweet pineapple rings, and sliced jalapeños.",
            priceOptions = listOf(PriceOption("Small", 159.0), PriceOption("Medium", 259.0), PriceOption("Large", 409.0))
        ),
        MenuItem(
            id = "nvp_tandoori",
            name = "Chicken Tandoori Pizza",
            category = MenuCategory.NON_VEG_PIZZA,
            description = "Smoky oven-barbecued tandoori chicken chunks, sweet onions, juicy tomatoes, spiced cheese, and whole sliced green hot peppers.",
            priceOptions = listOf(PriceOption("Small", 179.0), PriceOption("Medium", 289.0), PriceOption("Large", 439.0))
        ),
        MenuItem(
            id = "nvp_supreme",
            name = "Chicken Supreme Pizza",
            category = MenuCategory.NON_VEG_PIZZA,
            description = "Loaded with double meat portions: classic chicken tikka chunks and fiery peri-peri spiced chicken shreds, alongside onions and tomatoes.",
            priceOptions = listOf(PriceOption("Small", 179.0), PriceOption("Medium", 289.0), PriceOption("Large", 439.0))
        ),
        MenuItem(
            id = "nvp_dazzle",
            name = "Chicken Dazzle Pizza",
            category = MenuCategory.NON_VEG_PIZZA,
            description = "Super loaded: tandoori chicken, tikka portions, and peri-peri chicken layers, baked in mozzarella, onions, and fresh ground green chillies.",
            priceOptions = listOf(PriceOption("Small", 199.0), PriceOption("Medium", 309.0), PriceOption("Large", 479.0))
        ),
        MenuItem(
            id = "nvp_feast",
            name = "Chicken Feast Pizza",
            category = MenuCategory.NON_VEG_PIZZA,
            description = "Carnivore delight loaded with savory roasted chicken strips, double baked tandoori fragments, tikka slices, and fiery peri-peri shredded meat.",
            priceOptions = listOf(PriceOption("Small", 199.0), PriceOption("Medium", 309.0), PriceOption("Large", 479.0))
        ),

        // === VEG STARTERS ===
        MenuItem("vs_fries", "French Fries", MenuCategory.VEG_STARTER, "Salty, crispy, golden potato slices.", singlePrice = 89.0),
        MenuItem("vs_peri_fries", "Peri Peri Fries", MenuCategory.VEG_STARTER, "Tossed in fiery African peri-peri spices.", singlePrice = 99.0),
        MenuItem("vs_nuggets", "Veg Nuggets", MenuCategory.VEG_STARTER, "Crispy fried golden vegetable nuggets.", singlePrice = 89.0),
        MenuItem("vs_cheese_kiwis", "Cheese Kiwis", MenuCategory.VEG_STARTER, "Delicious mozzarella-stuffed melting balls.", singlePrice = 99.0),
        MenuItem("vs_garlic_bread", "Cheese Garlic Bread", MenuCategory.VEG_STARTER, "Thick slices topped with melting garlic-butter and mozzarella.", singlePrice = 109.0),

        // === NON-VEG STARTERS ===
        MenuItem("nvs_popcorn", "Chicken Popcorn", MenuCategory.NON_VEG_STARTER, "Bite-sized seasoned chicken cubes fried crispy.", singlePrice = 109.0),
        MenuItem("nvs_strips", "Chicken Strips", MenuCategory.NON_VEG_STARTER, "Tender crumb-coated seasoned chicken tenders.", singlePrice = 109.0),
        MenuItem("nvs_wings", "Chicken Wings", MenuCategory.NON_VEG_STARTER, "Crispy wings tossed in special CRAVE hot rub.", singlePrice = 119.0),
        MenuItem("nvs_lollipop", "Chicken Lollipop", MenuCategory.NON_VEG_STARTER, "Drumettes reshaped, heavily battered, and deep-fried.", singlePrice = 119.0),
        MenuItem("nvs_garlic_bread", "Chicken Garlic Bread", MenuCategory.NON_VEG_STARTER, "Garlic bread toasted with chunks of spiced chicken.", singlePrice = 119.0),
        MenuItem("nvs_overload", "Chicken Overload Fries", MenuCategory.NON_VEG_STARTER, "Fries loaded with shredded chicken, cheese, and spicy house sauce.", singlePrice = 179.0),

        // === FRIED CHICKEN ===
        MenuItem("fc_1pcs", "Fried Chicken (1 Pcs)", MenuCategory.FRIED_CHICKEN, "Signature crispy southern fried chicken.", singlePrice = 89.0),
        MenuItem("fc_2pcs", "Fried Chicken (2 Pcs)", MenuCategory.FRIED_CHICKEN, "Crisp batter-locked savory crunch chicken drumsticks.", singlePrice = 169.0),
        MenuItem("fc_4pcs", "Fried Chicken (4 Pcs)", MenuCategory.FRIED_CHICKEN, "Medium share box with secret spice mix marinade.", singlePrice = 319.0),
        MenuItem("fc_8pcs", "Fried Chicken (8 Pcs)", MenuCategory.FRIED_CHICKEN, "The ultimate family share bucket of golden goodness.", singlePrice = 599.0),

        // === VEG BURGERS ===
        MenuItem("vb_zinger", "Veg Zinger Burger", MenuCategory.VEG_BURGER, "Crispy vegetable potato crop patty inside sesame buns with lettuce.", singlePrice = 99.0),
        MenuItem("vb_panner", "Spicy Paneer Burger", MenuCategory.VEG_BURGER, "Thick golden panko-crusted cottage cheese paneer block layered with hot mayo.", singlePrice = 109.0),
        MenuItem("vb_cheese", "Double Cheese Burger", MenuCategory.VEG_BURGER, "Two melting yellow cheddar cheese slices with a veggie patty.", singlePrice = 129.0),

        // === NON-VEG BURGERS ===
        MenuItem("nvb_classic", "Chicken Classic Burger", MenuCategory.NON_VEG_BURGER, "Seared chicken breast patty, crisp head lettuce, and mayo.", singlePrice = 109.0),
        MenuItem("nvb_crispy", "Chicken Crispy Burger", MenuCategory.NON_VEG_BURGER, "Golden crumbed thigh-packed extra crunch patty with secret burger sauce.", singlePrice = 119.0),
        MenuItem("nvb_tandoori", "Chicken Tandoori Burger", MenuCategory.NON_VEG_BURGER, "Chicken breast patty dipped in rich, spiced Indian tandoori sauce.", singlePrice = 119.0),
        MenuItem("nvb_peri", "Chicken Peri Peri Burger", MenuCategory.NON_VEG_BURGER, "Searing hot breast chicken patty bathed in African peri peri cream.", singlePrice = 119.0),
        MenuItem("nvb_double", "Chicken Double Decker", MenuCategory.NON_VEG_BURGER, "Two heavy, thick fried chicken strips double stacked with double cheese.", singlePrice = 189.0),

        // === COMBO DEALS ===
        MenuItem(
            id = "cb_pizza_small_v",
            name = "Small Pizza Combo (Veg)",
            category = MenuCategory.COMBOS,
            description = "Small Veg Pizza of choice + French Fries + Mint Mojito.",
            singlePrice = 289.0
        ),
        MenuItem(
            id = "cb_pizza_small_nv",
            name = "Small Pizza Combo (Non-Veg)",
            category = MenuCategory.COMBOS,
            description = "Small chicken Pizza of choice + French Fries + Mint Mojito.",
            singlePrice = 309.0
        ),
        MenuItem(
            id = "cb_pizza_med_v",
            name = "Medium Pizza Combo (Veg)",
            category = MenuCategory.COMBOS,
            description = "Medium Veg Pizza of choice + French Fries + Mint Mojito.",
            singlePrice = 409.0
        ),
        MenuItem(
            id = "cb_pizza_med_nv",
            name = "Medium Pizza Combo (Non-Veg)",
            category = MenuCategory.COMBOS,
            description = "Medium chicken Pizza of choice + French Fries + Mint Mojito.",
            singlePrice = 439.0
        ),
        MenuItem(
            id = "cb_burger_v",
            name = "Burger Combo (Veg)",
            category = MenuCategory.COMBOS,
            description = "Any Veg Burger + French Fries + Mint Mojito.",
            singlePrice = 259.0
        ),
        MenuItem(
            id = "cb_burger_nv",
            name = "Burger Combo (Non-Veg)",
            category = MenuCategory.COMBOS,
            description = "Any Non-Veg Burger + French Fries + Mint Mojito.",
            singlePrice = 279.0
        ),
        MenuItem(
            id = "cb_fried_chicken",
            name = "Fried Chicken Combo",
            category = MenuCategory.COMBOS,
            description = "2 Pcs Crispy Fried Chicken + French Fries + Mint Mojito.",
            singlePrice = 409.0
        ),
        MenuItem(
            id = "cb_burger_fried",
            name = "Burger & Fried Chicken Combo",
            category = MenuCategory.COMBOS,
            description = "Any choice Burger + 2 Pcs Crispy Chicken + French Fries + Mint Mojito.",
            singlePrice = 459.0
        ),
        MenuItem(
            id = "cb_pizza_fried",
            name = "Pizza & Fried Chicken Combo",
            category = MenuCategory.COMBOS,
            description = "Small Pizza of choice + 2 Pcs Chicken + French Fries + Mint Mojito.",
            singlePrice = 459.0
        ),

        // === WAFFLES ===
        MenuItem("wf_milk", "Belgians Milk Chocolate Waffle", MenuCategory.WAFFLE, "Smothered in creamy sweet milk chocolate.", singlePrice = 150.0),
        MenuItem("wf_dark", "Belgians Dark Chocolate Waffle", MenuCategory.WAFFLE, "Rich, bitter-sweet premium dark cocoa syrup layers.", singlePrice = 150.0),
        MenuItem("wf_white", "Belgians White Chocolate Waffle", MenuCategory.WAFFLE, "Drizzled with smooth sweet white chocolate sauce.", singlePrice = 150.0),
        MenuItem("wf_double_dark", "Choco Overload Dark Waffle", MenuCategory.WAFFLE, "Dual layer dark chocolate compound for cocoa lovers.", singlePrice = 160.0),
        MenuItem("wf_kitkat", "KitKat Waffle", MenuCategory.WAFFLE, "Crushed crispy waffle cookies and Nestlé KitKat fragments.", singlePrice = 160.0),
        MenuItem("wf_oreo", "Oreo Waffle", MenuCategory.WAFFLE, "Oreos crumbled into dynamic milk fudge glaze.", singlePrice = 160.0),
        MenuItem("wf_velvet", "Red Velvet Waffle", MenuCategory.WAFFLE, "Crimson red vanilla crust iced with cream cheese topping.", singlePrice = 160.0),
        MenuItem("wf_double_choco", "Double Chocolate Waffle", MenuCategory.WAFFLE, "Chocolate base waffle doused in dark and white chips.", singlePrice = 170.0),
        MenuItem("wf_cotton", "Cotton Candy Waffle", MenuCategory.WAFFLE, "Sweet pink candy sprinkles with white fluff and marshmallow drips.", singlePrice = 170.0),
        MenuItem("wf_triple", "Triple Chocolate Waffle", MenuCategory.WAFFLE, "The ultimate combo: Milk, Dark, and White chocolate chips with sugar confetti.", singlePrice = 180.0),

        // === BROWNIES ===
        MenuItem("br_classic", "Chocolate Brownie", MenuCategory.BROWNIE, "Classic, dense, fudgy chocolate square slice.", singlePrice = 79.0),
        MenuItem("br_double", "Double Chocolate Brownie", MenuCategory.BROWNIE, "Loaded inside and out with melting hot chocolate chips.", singlePrice = 99.0),
        MenuItem("br_triple", "Triple Chocolate Brownie", MenuCategory.BROWNIE, "Baked with milk chunks, white blocks, and dark glaze swirls.", singlePrice = 119.0),
        MenuItem("br_icecream", "Brownie with Ice Cream", MenuCategory.BROWNIE, "Warm fudgy brownie topped with a scoop of premium vanilla ice cream.", singlePrice = 129.0),
        MenuItem("br_dead_dark", "Dead Dark Chocolate Brownie", MenuCategory.BROWNIE, "Searing hot pure cocoa fudge with dark chocolate chips and sugar glaze.", singlePrice = 179.0),

        // === SMOOTHIES ===
        MenuItem("sm_coffee", "Cold Coffee", MenuCategory.SMOOTHIES, "Double shot espresso blended with chilled milk and ice cream.", singlePrice = 99.0),
        MenuItem("sm_vanilla", "Vanilla Smoothie", MenuCategory.SMOOTHIES, "Velvety blend of fresh dynamic French vanilla pods.", singlePrice = 99.0),
        MenuItem("sm_strawberry", "Strawberry Smoothie", MenuCategory.SMOOTHIES, "Rich thick blend of mountain strawberries and cold milk.", singlePrice = 99.0),
        MenuItem("sm_chocolate", "Chocolate Smoothie", MenuCategory.SMOOTHIES, "Intense Dutch chocolate powder whipped with vanilla cream.", singlePrice = 99.0),
        MenuItem("sm_butterscotch", "Butterscotch Smoothie", MenuCategory.SMOOTHIES, "Caramelized brown sugar toffee blended with milk.", singlePrice = 99.0),
        MenuItem("sm_black", "Blackcurrant Smoothie", MenuCategory.SMOOTHIES, "Tart and sweet purple forest berries blend.", singlePrice = 109.0),
        MenuItem("sm_oreo", "Oreo Smoothie", MenuCategory.SMOOTHIES, "Oreo cookies blended with sweet cream and vanilla beans.", singlePrice = 109.0),

        // === VEG WRAPS ===
        MenuItem("wr_classic_v", "Veg Classic Wrap", MenuCategory.VEG_WRAPS, "Fresh garden crops, fried potato slices, and sweet mayo wrap.", singlePrice = 99.0),
        MenuItem("wr_paneer_v", "Spicy Paneer Wrap", MenuCategory.VEG_WRAPS, "Diced marinated paneer, capsicums, red peppers, and tandoori glaze.", singlePrice = 109.0),

        // === NON-VEG WRAPS ===
        MenuItem("wr_crispy_nv", "Chicken Crispy Wrap", MenuCategory.NON_VEG_WRAPS, "Crunchy golden chicken tenders wrapped with lettuce, cheese, and garlic sauce.", singlePrice = 109.0),
        MenuItem("wr_tandoori_nv", "Chicken Tandoori Wrap", MenuCategory.NON_VEG_WRAPS, "Spiced roasted tandoori chicken shreds, onion rings, and tandoori mayo.", singlePrice = 119.0),
        MenuItem("wr_tikka_nv", "Chicken Tikka Wrap", MenuCategory.NON_VEG_WRAPS, "Oven baked chicken tikka, spicy red tandoori dust, green pepper, and wrap sauce.", singlePrice = 119.0),
        MenuItem("wr_peri_nv", "Chicken Peri Peri Wrap", MenuCategory.NON_VEG_WRAPS, "Tender shredded chicken marinated in raging peri peri chilli seasoning and mayo.", singlePrice = 119.0),

        // === MOCKTAILS ===
        MenuItem("mc_mint", "Mint Mojito", MenuCategory.MOCKTAILS, "Refreshing crush of fresh mint leaves, lime juice, brown sugar, and soda.", singlePrice = 99.0),
        MenuItem("mc_straw", "Strawberry Mojito", MenuCategory.MOCKTAILS, "Sweet wild strawberries muddled with mint leaves and club soda.", singlePrice = 99.0),
        MenuItem("mc_blue", "Blue Curaco", MenuCategory.MOCKTAILS, "Sweet, zesty orange peel cocktail styled blue.", singlePrice = 99.0),
        MenuItem("mc_black", "Blackcurrant Mojito", MenuCategory.MOCKTAILS, "Muddled mint and dynamic blackcurrant extract blended in soda.", singlePrice = 99.0),

        // === ICE CREAM ===
        MenuItem(
            id = "ic_vanilla",
            name = "Vanilla Ice Cream",
            category = MenuCategory.ICE_CREAM,
            description = "Rich, classic creamy dairy ice cream infused with pure vanilla extract.",
            priceOptions = listOf(PriceOption("Single Scoop", 45.0), PriceOption("Double Scoop", 69.0))
        ),
        MenuItem(
            id = "ic_strawberry",
            name = "Strawberry Ice Cream",
            category = MenuCategory.ICE_CREAM,
            description = "Creamy strawberry ice cream churned with actual handpicked fruit pieces.",
            priceOptions = listOf(PriceOption("Single Scoop", 45.0), PriceOption("Double Scoop", 69.0))
        ),
        MenuItem(
            id = "ic_chocolate",
            name = "Chocolate Ice Cream",
            category = MenuCategory.ICE_CREAM,
            description = "Smooth and rich chocolate ice cream loaded with premium milk chocolate flakes.",
            priceOptions = listOf(PriceOption("Single Scoop", 45.0), PriceOption("Double Scoop", 69.0))
        ),
        MenuItem(
            id = "ic_butterscotch",
            name = "Butterscotch Ice Cream",
            category = MenuCategory.ICE_CREAM,
            description = "Toffee crunch butterscotch ice cream layered with crunchy caramel praline pieces.",
            priceOptions = listOf(PriceOption("Single Scoop", 45.0), PriceOption("Double Scoop", 69.0))
        ),
        MenuItem(
            id = "ic_blackcurrent",
            name = "Blackcurrant Ice Cream",
            category = MenuCategory.ICE_CREAM,
            description = "Creamy dairy base infused with tart purple blackcurrant syrup swirl and whole berries.",
            priceOptions = listOf(PriceOption("Single Scoop", 45.0), PriceOption("Double Scoop", 69.0))
        )
    )

    // === CART CORE HANDLERS ===
    fun addToCart(item: MenuItem, sizeName: String?, price: Double, quantity: Int = 1) {
        val cartItemId = if (sizeName != null) "${item.id}_${sizeName.replace(" ", "")}" else item.id
        val currentCart = _cartState.value.toMutableList()
        val index = currentCart.indexOfFirst { it.id == cartItemId }

        if (index >= 0) {
            val oldItem = currentCart[index]
            currentCart[index] = oldItem.copy(quantity = oldItem.quantity + quantity)
        } else {
            currentCart.add(
                CartItem(
                    id = cartItemId,
                    menuItemId = item.id,
                    name = item.name,
                    selectedSize = sizeName,
                    unitPrice = price,
                    quantity = quantity,
                    category = item.category.displayName
                )
            )
        }
        _cartState.value = currentCart
    }

    fun removeFromCart(cartItemId: String) {
        val currentCart = _cartState.value.toMutableList()
        currentCart.removeAll { it.id == cartItemId }
        _cartState.value = currentCart
    }

    fun updateCartQuantity(cartItemId: String, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(cartItemId)
            return
        }
        val currentCart = _cartState.value.toMutableList()
        val index = currentCart.indexOfFirst { it.id == cartItemId }
        if (index >= 0) {
            currentCart[index] = currentCart[index].copy(quantity = quantity)
            _cartState.value = currentCart
        }
    }

    fun clearCart() {
        _cartState.value = emptyList()
    }

    // === ORDERING PLACEMENT ===
    fun placeOrder(customerName: String, customerPhone: String) {
        val cartItems = _cartState.value
        if (cartItems.isEmpty()) return

        val totalAmount = cartItems.sumOf { it.totalPrice }
        val serializedItems = jsonAdapter.toJson(cartItems)
        val shortId = (1000..9999).random()
        val orderRef = "#CRAVE-$shortId"

        val newOrder = Order(
            id = orderRef,
            customerName = customerName,
            customerPhone = customerPhone,
            itemsJson = serializedItems,
            totalAmount = totalAmount,
            status = "Pending",
            isOwnerNotified = false
        )

        viewModelScope.launch {
            repository.insertOrder(newOrder)
            _trackedOrderId.value = orderRef
            clearCart()
        }
    }

    // === OWNER CONTROLLER ACTIONS ===
    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
        }
    }

    fun acknowledgeNotification(orderId: String) {
        viewModelScope.launch {
            repository.updateOwnerNotified(orderId, true)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllOrders()
            _trackedOrderId.value = null
        }
    }

    fun trackExistingOrder(orderId: String) {
        _trackedOrderId.value = orderId
    }

    fun parseOrderItems(itemsJson: String): List<CartItem> {
        return try {
            jsonAdapter.fromJson(itemsJson) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun reorderOrder(order: Order) {
        val parsedItems = parseOrderItems(order.itemsJson)
        val currentCart = _cartState.value.toMutableList()
        parsedItems.forEach { parsed ->
            val index = currentCart.indexOfFirst { it.id == parsed.id }
            if (index >= 0) {
                val oldItem = currentCart[index]
                currentCart[index] = oldItem.copy(quantity = oldItem.quantity + parsed.quantity)
            } else {
                currentCart.add(parsed)
            }
        }
        _cartState.value = currentCart
    }
}
