package com.order

import com.eventbus.events.OrderItemData
import com.product.ProductRepository
import com.user.User
import com.user.UserRepository
import com.user.dto.UserResponse
import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import kotlin.collections.sumOf

@Service
class OrderServiceImpl(
    private val orderRepository: OrderRepository,
    private val orderItemRepository: OrderItemRepository,
    private val productRepository: ProductRepository,
    private val userRepository: UserRepository,
) : OrderServiceInterface {
    @Transactional
    override fun createOrder(
        user: UserResponse,
        items: List<OrderItemData>,
    ): Order {
        // Calculate total amount
        val totalAmount = items.sumOf { it.price * it.quantity.toBigDecimal() }

        val dbUser =
            userRepository
                .findById(user.id)
                .orElseThrow { EntityNotFoundException("User not found with id: ${user.id}") }

        val order = Order(user = dbUser, totalAmount = totalAmount.toDouble())
        val savedOrder = orderRepository.save(order)

        // Convert DTOs to entities
        val orderEntities =
            items.map { itemData ->
                val product =
                    productRepository
                        .findById(itemData.productId)
                        .orElseThrow { RuntimeException("Product not found: ${itemData.productId}") }

                OrderItem(
                    order = savedOrder,
                    product = product,
                    quantity = itemData.quantity,
                    price = itemData.price.toDouble(),
                )
            }

        // Save order items
        orderItemRepository.saveAll(orderEntities)

        return savedOrder
    }

    override fun getOrderById(id: Long): Order? = orderRepository.findById(id).orElse(null)

    override fun getOrdersByUser(user: User): List<Order> = orderRepository.findAll().filter { it.user == user }

    override fun getAllOrders(): List<Order> = orderRepository.findAll()

    override fun findPendingOrder(userId: Long): Order? = orderRepository.findByUserIdAndStatus(userId, OrderStatus.PENDING)

    override fun getOrderItems(orderId: Long): List<OrderItem> {
        getOrderById(orderId)
            ?: throw RuntimeException("Order not found: $orderId")

        return orderItemRepository.findByOrderId(orderId)
    }

    override fun markFulfilled(orderId: Long) {
        val order =
            orderRepository
                .findById(orderId)
                .orElseThrow { RuntimeException("Order not found: $orderId") }

        val updatedOrder = order.copy(status = OrderStatus.FULFILLED)
        orderRepository.save(updatedOrder)
    }
}
