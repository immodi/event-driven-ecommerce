package com.cart.dto

data class CartItemRequest(
    val userId: Long,
    val productId: Long,
    val quantity: Int? = null,
)
