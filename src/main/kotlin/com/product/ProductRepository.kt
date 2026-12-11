package com.product

import org.springframework.data.jpa.repository.JpaRepository

interface ProductRepository : JpaRepository<Product, Long> {
    fun findByName(name: String): List<Product>

    fun findByNameContainingIgnoreCase(name: String): List<Product>
}
