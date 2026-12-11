package com.order

import com.eventbus.events.OrderItemData
import com.user.User
import com.user.dto.UserResponse

interface OrderServiceInterface {
    fun createOrder(
        user: UserResponse,
        items: List<OrderItemData>,
    ): Order

    fun getOrderById(id: Long): Order?

    fun getOrdersByUser(user: User): List<Order>

    fun getAllOrders(): List<Order>

    fun findPendingOrder(userId: Long): Order?

    fun getOrderItems(orderId: Long): List<OrderItem>?

    fun markFulfilled(orderId: Long)
}
