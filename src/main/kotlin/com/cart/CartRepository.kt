package com.cart

import com.product.Product
import com.user.User
import org.springframework.data.jpa.repository.JpaRepository

interface CartRepository : JpaRepository<CartItem, Long> {
    fun findByUserAndProduct(
        user: User,
        product: Product,
    ): CartItem?

    fun findAllByUser(user: User): List<CartItem>

    fun deleteAllByUser(user: User)
}
