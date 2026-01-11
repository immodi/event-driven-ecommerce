package com.product

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.test.context.ContextConfiguration
import kotlin.test.assertEquals

@DataJpaTest
@AutoConfigureTestEntityManager
@ContextConfiguration(classes = [com.app.Application::class])
class ProductRepositoryTest {
    @Autowired
    private lateinit var productRepository: ProductRepository

    @Test
    fun `should save product with required fields`() {
        val product =
            Product(
                name = "Gaming Laptop",
                price = 1299.99,
                quantity = 1,
            )

        val saved = productRepository.save(product)

        assertNotNull(saved.id)
        assertEquals("Gaming Laptop", saved.name)
        assertEquals(1299.99, saved.price)
    }

    @Test
    fun `should save product with all fields`() {
        val product =
            Product(
                name = "Mechanical Keyboard",
                description = "RGB backlit keyboard",
                price = 149.99,
                imageUrl = "https://example.com/keyboard.jpg",
                category = "Peripherals",
                originalPrice = 199.99,
                quantity = 1,
            )

        val saved = productRepository.save(product)

        assertNotNull(saved.id)
        assertEquals("Mechanical Keyboard", saved.name)
        assertEquals("RGB backlit keyboard", saved.description)
        assertEquals(149.99, saved.price)
        assertEquals("https://example.com/keyboard.jpg", saved.imageUrl)
        assertEquals("Peripherals", saved.category)
        assertEquals(199.99, saved.originalPrice)
    }

    @Test
    fun `should find products by name`() {
        productRepository.save(Product(name = "Laptop", price = 999.99, quantity = 12))
        productRepository.save(Product(name = "Laptop", price = 1299.99, quantity = 1))
        productRepository.save(Product(name = "Mouse", price = 29.99, quantity = 11))

        val laptops = productRepository.findByName("Laptop")

        assertEquals(2, laptops.size)
        assertTrue(laptops.all { it.name == "Laptop" })
    }

    @Test
    fun `should return empty list when no products match name`() {
        productRepository.save(Product(name = "Keyboard", price = 79.99, quantity = 12))

        val result = productRepository.findByName("NonExistent")

        assertTrue(result.isEmpty())
    }

    @Test
    fun `should find product by id`() {
        val product = Product(name = "Monitor", price = 299.99, quantity = 12)
        val saved = productRepository.save(product)

        val found = productRepository.findById(saved.id).orElse(null)

        assertNotNull(found)
        assertEquals(saved.id, found?.id)
        assertEquals("Monitor", found?.name)
    }

    @Test
    fun `should delete product`() {
        val product = Product(name = "Headphones", price = 99.99, quantity = 12)
        val saved = productRepository.save(product)

        productRepository.deleteById(saved.id)

        val found = productRepository.findById(saved.id).orElse(null)
        assertNull(found)
    }

    @Test
    fun `should count all products`() {
        productRepository.save(Product(name = "Product1", price = 10.0, quantity = 12))
        productRepository.save(Product(name = "Product2", price = 20.0, quantity = 12))
        productRepository.save(Product(name = "Product3", price = 30.0, quantity = 12))

        val count = productRepository.count()

        assertEquals(3, count)
    }

    @Test
    fun `should handle null optional fields`() {
        val product =
            Product(
                name = "Basic Product",
                price = 50.0,
                description = null,
                imageUrl = null,
                category = null,
                originalPrice = null,
                quantity = 12,
            )

        val saved = productRepository.save(product)

        assertNotNull(saved.id)
        assertNull(saved.description)
        assertNull(saved.imageUrl)
        assertNull(saved.category)
        assertNull(saved.originalPrice)
    }
}
