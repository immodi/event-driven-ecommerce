package com.product

import com.app.Application
import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.Assertions.assertThrows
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
@ContextConfiguration(classes = [Application::class, ProductServiceImpl::class])
class ProductServiceTest {
    @Autowired
    private lateinit var productService: ProductServiceInterface

    @Autowired
    private lateinit var productRepository: ProductRepository

    @Test
    fun `should get all products`() {
        productRepository.save(Product(name = "A", price = 10.0, quantity = 5))
        productRepository.save(Product(name = "B", price = 20.0, quantity = 2))

        val products = productService.getAllProducts()
        assertEquals(2, products.size)
    }

    @Test
    fun `should get product by id`() {
        val saved = productRepository.save(Product(name = "Laptop", price = 999.99, quantity = 3))
        val found = productService.getProductById(saved.id)
        assertEquals(saved.id, found?.id)
        assertEquals("Laptop", found?.name)
    }

    @Test
    fun `should throw exception when product not found`() {
        val id = 999L
        val exception =
            assertThrows(EntityNotFoundException::class.java) {
                productService.getProductById(id)
            }
        assertTrue(exception.message!!.contains(id.toString()))
    }

    @Test
    fun `should add product`() {
        val product = Product(name = "Keyboard", price = 49.99, quantity = 10)
        val saved = productService.addProduct(product)

        assertNotNull(saved.id)
        assertEquals("Keyboard", saved.name)
    }

    @Test
    fun `should add random product`() {
        val saved = productService.addRandomProduct()
        assertNotNull(saved.id)
        assertTrue(saved.price in 20.0..500.0)
        assertTrue(listOf("Electronics", "Fashion", "Home", "Toys").contains(saved.category))
    }

    @Test
    fun `should delete product`() {
        val saved = productRepository.save(Product(name = "Mouse", price = 29.99, quantity = 5))
        productService.deleteProduct(saved.id)
        val found = productRepository.findById(saved.id).orElse(null)
        assertNull(found)
    }

    @Test
    fun `should throw exception when deleting non-existent product`() {
        val id = 999L
        val exception =
            assertThrows(EntityNotFoundException::class.java) {
                productService.deleteProduct(id)
            }
        assertTrue(exception.message!!.contains(id.toString()))
    }
}
