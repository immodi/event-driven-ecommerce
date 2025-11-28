package com.inventory

import com.product.Product
import jakarta.persistence.*

@Entity
@Table(name = "inventory")
data class InventoryItem(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @OneToOne
    @JoinColumn(name = "product_id", nullable = false)
    val product: Product,

    @Column(nullable = false)
    val quantity: Int
)
