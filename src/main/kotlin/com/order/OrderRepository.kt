package com.order

import org.springframework.data.jpa.repository.JpaRepository

interface OrderRepository : JpaRepository<Order, Long> {
    fun findByUserIdAndStatus(
        userId: Long,
        status: OrderStatus,
    ): Order?
}
