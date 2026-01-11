package com.cart

import com.app.Application
import com.product.Product
import com.user.User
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
@ContextConfiguration(classes = [Application::class])
class CartRepositoryTest {
    @Autowired
    private lateinit var cartRepository: CartRepository

    @Autowired
    private lateinit var productRepository: com.product.ProductRepository

    @Autowired
    private lateinit var userRepository: com.user.UserRepository

    @Test
    fun `should save a cart item`() {
        val user = userRepository.save(User(name = "Alice", email = "alice@test.com", passwordHash = "hash"))
        val product = productRepository.save(Product(name = "Laptop", price = 1000.0, quantity = 10))

        val cartItem = CartItem(user = user, product = product, quantity = 2)
        val saved = cartRepository.save(cartItem)

        assertNotNull(saved.id)
        assertEquals(user.id, saved.user?.id ?: 0)
        assertEquals(product.id, saved.product?.id ?: 0)
        assertEquals(2, saved.quantity)
    }

    @Test
    fun `should find cart item by user and product`() {
        val user = userRepository.save(User(name = "Bob", email = "bob@test.com", passwordHash = "hash"))
        val product = productRepository.save(Product(name = "Keyboard", price = 50.0, quantity = 5))

        val cartItem = cartRepository.save(CartItem(user = user, product = product, quantity = 1))

        val found = cartRepository.findByUserAndProduct(user, product)
        assertNotNull(found)
        assertEquals(cartItem.id, found?.id)
        assertEquals(1, found?.quantity)
    }

    @Test
    fun `should return null when no cart item exists for user and product`() {
        val user = userRepository.save(User(name = "Charlie", email = "charlie@test.com", passwordHash = "hash"))
        val product = productRepository.save(Product(name = "Mouse", price = 25.0, quantity = 20))

        val found = cartRepository.findByUserAndProduct(user, product)
        assertNull(found)
    }

    @Test
    fun `should find all cart items for a user`() {
        val user = userRepository.save(User(name = "David", email = "david@test.com", passwordHash = "hash"))
        val product1 = productRepository.save(Product(name = "Monitor", price = 200.0, quantity = 5))
        val product2 = productRepository.save(Product(name = "Chair", price = 150.0, quantity = 2))

        cartRepository.save(CartItem(user = user, product = product1, quantity = 1))
        cartRepository.save(CartItem(user = user, product = product2, quantity = 2))

        val items = cartRepository.findAllByUser(user)
        assertEquals(2, items.size)
        assertTrue(items.any { it.product?.id == product1.id })
        assertTrue(items.any { it.product?.id == product2.id })
    }

    @Test
    fun `should delete all cart items for a user`() {
        val user = userRepository.save(User(name = "Eve", email = "eve@test.com", passwordHash = "hash"))
        val product = productRepository.save(Product(name = "Desk", price = 300.0, quantity = 1))

        cartRepository.save(CartItem(user = user, product = product, quantity = 1))

        cartRepository.deleteAllByUser(user)

        val items = cartRepository.findAllByUser(user)
        assertTrue(items.isEmpty())
    }
}
