package com.cart

import org.springframework.data.jpa.repository.JpaRepository

interface CartRepository : JpaRepository<CartItem, Long>
