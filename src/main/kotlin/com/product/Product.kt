package com.product

import jakarta.persistence.*

@Entity
@Table(name = "products")
data class Product(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val name: String,

    val description: String? = null,

    @Column(nullable = false)
    val price: Double,

    // Additional fields for the frontend
    val imageUrl: String? = null,
    val category: String? = null,
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val originalPrice: Double? = null,
    val badge: String? = null
)
