package com.product

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "products")
data class Product(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @Column(nullable = false)
    val name: String = "",
    val description: String? = null,
    @Column(nullable = false)
    val price: Double = 0.0,
    val imageUrl: String? = null,
    val category: String? = null,
    val originalPrice: Double? = null,
    @Column(nullable = false)
    val quantity: Int = 0,
)
