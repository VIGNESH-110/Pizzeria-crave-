package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    val id: String, // Unique Order reference, e.g., #CRAVE-4821
    val customerName: String,
    val customerPhone: String,
    val itemsJson: String, // Serialized list of CartItem as JSON
    val totalAmount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String, // "Pending", "Preparing", "Out for Delivery", "Completed"
    val isOwnerNotified: Boolean = false // Triggers local dashboard banner system alerts in the Owner view
)
