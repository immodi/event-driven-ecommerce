package com.product

interface ProductServiceInterface {
    fun getAllProducts(): List<Product>

    fun getProductById(id: Long): Product?

    fun addProduct(product: Product): Product

    fun addRandomProduct(): Product

    fun deleteProduct(id: Long)
}
