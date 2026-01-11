package com.order

import com.product.Product
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "order_items")
data class OrderItem(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    val order: Order? = null,
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    val product: Product? = null,
    @Column(nullable = false)
    val quantity: Int = 0,
    @Column(nullable = false)
    val price: Double = 0.toDouble(),
)
