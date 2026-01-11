package com.cart

import com.cart.dto.CartItemRequest
import com.cart.dto.CartItemResponse
import com.eventbus.EventBus
import com.eventbus.events.CartItemAddedEvent
import com.eventbus.events.OrderCreatedEvent
import com.eventbus.events.OrderItemData
import com.product.ProductRepository
import com.user.UserRepository
import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
@Transactional
class CartServiceImpl(
    private val cartRepository: CartRepository,
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository,
    private val eventBus: EventBus,
) : CartServiceInterface {
    override fun addToCart(
        userId: Long,
        productId: Long,
        quantity: Int,
    ) {
        val user =
            userRepository
                .findById(userId)
                .orElseThrow { EntityNotFoundException("User not found") }
        val product =
            productRepository
                .findById(productId)
                .orElseThrow { EntityNotFoundException("Product not found") }
        val existingItem = cartRepository.findByUserAndProduct(user, product)

        if (existingItem != null) {
            // increment quantity
            cartRepository.save(existingItem.copy(quantity = existingItem.quantity + quantity))
        } else {
            val cartItem = CartItem(user = user, product = product, quantity = quantity)
            cartRepository.save(cartItem)
        }

        val totalPrice = BigDecimal.valueOf(product.price) * BigDecimal.valueOf(quantity.toLong())

        eventBus.publishAsync(
            "cart-events",
            CartItemAddedEvent(
                aggregateId = userId,
                productId = productId,
                quantity = quantity,
                price = totalPrice,
            ),
        )
    }

    override fun removeFromCart(
        userId: Long,
        productId: Long,
    ) {
        val user =
            userRepository
                .findById(userId)
                .orElseThrow { EntityNotFoundException("User not found") }
        val product =
            productRepository
                .findById(productId)
                .orElseThrow { EntityNotFoundException("Product not found") }

        val existingItem =
            cartRepository.findByUserAndProduct(user, product)
                ?: throw EntityNotFoundException("Cart item not found")

        cartRepository.delete(existingItem)
    }

    override fun updateCartItem(
        userId: Long,
        productId: Long,
        quantity: Int,
    ) {
        if (quantity <= 0) {
            removeFromCart(userId, productId)
            return
        }

        val user =
            userRepository
                .findById(userId)
                .orElseThrow { EntityNotFoundException("User not found") }
        val product =
            productRepository
                .findById(productId)
                .orElseThrow { EntityNotFoundException("Product not found") }

        val existingItem =
            cartRepository.findByUserAndProduct(user, product)
                ?: throw EntityNotFoundException("Cart item not found")

        cartRepository.save(existingItem.copy(quantity = quantity))
    }

    override fun getCartItems(userId: Long): List<CartItemResponse> {
        val user =
            userRepository
                .findById(userId)
                .orElseThrow { EntityNotFoundException("User not found") }

        return cartRepository.findAllByUser(user).map { cartItem ->
            CartItemResponse(
                productId = cartItem.product?.id ?: 0,
                productName = cartItem.product?.name ?: "",
                quantity = cartItem.quantity,
                price = cartItem.product?.price ?: 0.toDouble(),
            )
        }
    }

    override fun addOrUpdateCart(request: CartItemRequest) {
        val qty = request.quantity ?: 1
        if (qty <= 0) {
            removeFromCart(request.userId, request.productId)
        } else {
            updateCartItem(request.userId, request.productId, qty)
        }
    }

    override fun clearCart(userId: Long) {
        val user =
            userRepository
                .findById(userId)
                .orElseThrow { EntityNotFoundException("User not found") }

        cartRepository.deleteAllByUser(user)
    }

    override fun checkoutCart(userId: Long) {
        val user =
            userRepository
                .findById(userId)
                .orElseThrow { EntityNotFoundException("User not found") }

        val cartItems = cartRepository.findAllByUser(user)
        if (cartItems.isEmpty()) throw IllegalStateException("Cart is empty")

        val totalAmount =
            cartItems.fold(BigDecimal.ZERO) { acc, item ->
                acc + BigDecimal.valueOf(item.product?.price ?: 0.toDouble()) * BigDecimal.valueOf(item.quantity.toLong())
            }

        val orderItems =
            cartItems.map { item ->
                val price = BigDecimal.valueOf(item.product?.price ?: 0.toDouble())
                OrderItemData(
                    productId = item.product?.id ?: 0,
                    productName = item.product?.name,
                    quantity = item.quantity,
                    price = price,
                    subtotal = price * BigDecimal.valueOf(item.quantity.toLong()),
                )
            }

        val orderId = UUID.randomUUID().mostSignificantBits.let { if (it < 0) -it else it }
        val orderEvent =
            OrderCreatedEvent(
                aggregateId = orderId,
                userId = userId,
                totalAmount = totalAmount,
                status = "PENDING",
                items = orderItems,
            )

        eventBus.publishAsync("order-events", orderEvent)

        cartRepository.deleteAllByUser(user)
    }
}
