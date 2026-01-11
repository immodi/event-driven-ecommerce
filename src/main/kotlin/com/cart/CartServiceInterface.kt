package com.cart

import com.cart.dto.CartItemRequest
import com.cart.dto.CartItemResponse

interface CartServiceInterface {
    fun addToCart(
        userId: Long,
        productId: Long,
        quantity: Int,
    )

    fun removeFromCart(
        userId: Long,
        productId: Long,
    )

    fun updateCartItem(
        userId: Long,
        productId: Long,
        quantity: Int,
    )

    fun getCartItems(userId: Long): List<CartItemResponse>

    fun addOrUpdateCart(request: CartItemRequest)

    fun clearCart(userId: Long)

    fun checkoutCart(userId: Long)
}
