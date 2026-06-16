package com.example.data.repository

import com.example.data.database.OrderDao
import com.example.data.model.Order
import kotlinx.coroutines.flow.Flow

class OrderRepository(private val orderDao: OrderDao) {
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()

    fun getOrderById(orderId: String): Flow<Order?> = orderDao.getOrderById(orderId)

    suspend fun insertOrder(order: Order) {
        orderDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(orderId: String, status: String) {
        orderDao.updateOrderStatus(orderId, status)
    }

    suspend fun updateOwnerNotified(orderId: String, notified: Boolean) {
        orderDao.updateOwnerNotified(orderId, notified)
    }

    suspend fun clearAllOrders() {
        orderDao.clearAllOrders()
    }
}
