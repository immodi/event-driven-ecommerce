package com.cart

import com.cart.dto.CartItemRequest
import com.cart.dto.CartItemResponse
import com.product.ProductRepository
import com.user.UserRepository
import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class CartServiceImpl(
    private val cartRepository: CartRepository,
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository,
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
                productId = cartItem.product.id,
                productName = cartItem.product.name,
                quantity = cartItem.quantity,
                price = cartItem.product.price,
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
}
