package com.product

import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import kotlin.random.Random

@Service
@Transactional
class ProductServiceImpl(
    private val productRepository: ProductRepository,
) : ProductServiceInterface {
    override fun getAllProducts(): List<Product> = productRepository.findAll()

    override fun getProductById(id: Long): Product =
        productRepository
            .findById(id)
            .orElseThrow { EntityNotFoundException("Product not found with id: $id") }

    override fun addProduct(product: Product): Product = productRepository.save(product)

    override fun addRandomProduct(): Product {
        val randomPrice = String.format("%.2f", Random.nextDouble(20.0, 500.0)).toDouble()
        val randomProduct =
            Product(
                name = "Random Product",
                description = "This is a randomly generated product",
                price = randomPrice,
                originalPrice = String.format("%.2f", randomPrice * 1.2).toDouble(),
                imageUrl = "",
                category = listOf("Electronics", "Fashion", "Home", "Toys").random(),
                quantity = Random.nextInt(1, 100),
            )
        return productRepository.save(randomProduct)
    }

    override fun deleteProduct(id: Long) {
        if (!productRepository.existsById(id)) {
            throw EntityNotFoundException("Product not found with id: $id")
        }
        productRepository.deleteById(id)
    }

    override fun searchProducts(name: String): List<Product> =
        productRepository.findByNameContainingIgnoreCase(name)
}
