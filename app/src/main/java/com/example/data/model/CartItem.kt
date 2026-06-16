package com.example.data.model

data class CartItem(
    val id: String, // Generated unique cart identifier: "menuItemId_selectedSize"
    val menuItemId: String,
    val name: String,
    val selectedSize: String?, // "Small", "Medium", "Large", "Single", "Double" or null
    val unitPrice: Double,
    val quantity: Int,
    val category: String
) {
    val totalPrice: Double get() = unitPrice * quantity
}
