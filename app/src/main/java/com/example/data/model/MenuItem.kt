package com.example.data.model

sealed class MenuSize {
    object None : MenuSize()
    
    // For Pizzas
    object Small : MenuSize()
    object Medium : MenuSize()
    object Large : MenuSize()
    
    // For Ice Creams
    object Single : MenuSize()
    object Double : MenuSize()
}

data class PriceOption(
    val sizeName: String, // "Small", "Medium", "Large", "Single", "Double", etc.
    val price: Double
)

enum class MenuCategory(val displayName: String, val iconName: String) {
    VEG_PIZZA("Veg Pizza", "local_pizza"),
    NON_VEG_PIZZA("Non-Veg Pizza", "pizza"),
    VEG_STARTER("Veg Starters", "lunch_dining"),
    NON_VEG_STARTER("Non-Veg Starters", "kebab_dining"),
    FRIED_CHICKEN("Fried Chicken", "restaurant"),
    VEG_BURGER("Veg Burgers", "fastfood"),
    NON_VEG_BURGER("Non-Veg Burgers", "fastfood"),
    COMBOS("Combo Deals", "local_offer"),
    WAFFLE("Waffles", "cake"),
    BROWNIE("Brownies", "cookie"),
    SMOOTHIES("Smoothies", "local_drink"),
    VEG_WRAPS("Veg Wraps", "wrap_text"),
    NON_VEG_WRAPS("Non-Veg Wraps", "wrap_text"),
    MOCKTAILS("Mocktails", "liquor"),
    ICE_CREAM("Ice Cream", "icecream")
}

data class MenuItem(
    val id: String,
    val name: String,
    val category: MenuCategory,
    val description: String = "",
    val priceOptions: List<PriceOption> = emptyList(),
    val singlePrice: Double = 0.0,
    val imagePlaceholderUrl: String = ""
) {
    val isMultiSized: Boolean get() = priceOptions.isNotEmpty()
    
    val displayPrice: String
        get() = if (isMultiSized) {
            "₹${priceOptions.first().price} - ₹${priceOptions.last().price}"
        } else {
            "₹$singlePrice"
        }
}
