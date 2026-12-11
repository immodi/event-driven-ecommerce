package com.cart

import com.app.Application
import com.cart.dto.CartItemRequest
import com.eventbus.EventBus
import com.product.Product
import com.product.ProductRepository
import com.user.User
import com.user.UserRepository
import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.mockito.Mockito.mock
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.test.context.ContextConfiguration
import kotlin.test.assertEquals

@DataJpaTest
@AutoConfigureTestEntityManager
@Import(CartServiceTest.TestConfig::class)
@ContextConfiguration(
    classes = [
        Application::class,
        CartServiceImpl::class,
    ],
)
class CartServiceTest {
    @Configuration
    class TestConfig {
        @Bean
        fun eventBus(): EventBus = mock()
    }

    @Autowired
    private lateinit var cartService: CartServiceInterface

    @Autowired
    private lateinit var cartRepository: CartRepository

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var productRepository: ProductRepository

    private fun createUser(): User =
        userRepository.save(
            User(
                name = "Test User",
                email = "test@example.com",
                passwordHash = "hashed",
            ),
        )

    private fun createProduct(): Product =
        productRepository.save(
            Product(
                name = "Test Product",
                price = 100.0,
                quantity = 10,
            ),
        )

    @Test
    fun `should add product to cart`() {
        val user = createUser()
        val product = createProduct()

        cartService.addToCart(user.id, product.id, 2)

        val cartItems = cartRepository.findAllByUser(user)
        assertEquals(1, cartItems.size)
        assertEquals(2, cartItems.first().quantity)
    }

    @Test
    fun `should increment quantity if product already in cart`() {
        val user = createUser()
        val product = createProduct()

        cartService.addToCart(user.id, product.id, 1)
        cartService.addToCart(user.id, product.id, 3)

        val cartItem = cartRepository.findByUserAndProduct(user, product)
        assertNotNull(cartItem)
        assertEquals(4, cartItem!!.quantity)
    }

    @Test
    fun `should remove product from cart`() {
        val user = createUser()
        val product = createProduct()

        cartService.addToCart(user.id, product.id, 1)
        cartService.removeFromCart(user.id, product.id)

        val cartItems = cartRepository.findAllByUser(user)
        assertTrue(cartItems.isEmpty())
    }

    @Test
    fun `should update cart item quantity`() {
        val user = createUser()
        val product = createProduct()

        cartService.addToCart(user.id, product.id, 1)
        cartService.updateCartItem(user.id, product.id, 5)

        val cartItem = cartRepository.findByUserAndProduct(user, product)
        assertEquals(5, cartItem!!.quantity)
    }

    @Test
    fun `should remove item when quantity is zero`() {
        val user = createUser()
        val product = createProduct()

        cartService.addToCart(user.id, product.id, 3)
        cartService.updateCartItem(user.id, product.id, 0)

        val cartItems = cartRepository.findAllByUser(user)
        assertTrue(cartItems.isEmpty())
    }

    @Test
    fun `should return cart items as response DTO`() {
        val user = createUser()
        val product = createProduct()

        cartService.addToCart(user.id, product.id, 2)

        val items = cartService.getCartItems(user.id)
        assertEquals(1, items.size)

        val item = items.first()
        assertEquals(product.id, item.productId)
        assertEquals("Test Product", item.productName)
        assertEquals(2, item.quantity)
        assertEquals(100.0, item.price)
    }

    @Test
    fun `should clear cart`() {
        val user = createUser()
        val product1 = createProduct()
        val product2 =
            productRepository.save(
                Product(name = "Another Product", price = 50.0, quantity = 5),
            )

        cartService.addToCart(user.id, product1.id, 1)
        cartService.addToCart(user.id, product2.id, 2)

        cartService.clearCart(user.id)

        val cartItems = cartRepository.findAllByUser(user)
        assertTrue(cartItems.isEmpty())
    }

    @Test
    fun `should throw exception when user not found`() {
        val exception =
            assertThrows(EntityNotFoundException::class.java) {
                cartService.getCartItems(999L)
            }
        assertTrue(exception.message!!.contains("User not found"))
    }

    @Test
    fun `should throw exception when product not found`() {
        val user = createUser()

        val exception =
            assertThrows(EntityNotFoundException::class.java) {
                cartService.addToCart(user.id, 999L, 1)
            }
        assertTrue(exception.message!!.contains("Product not found"))
    }

    @Test
    fun `addOrUpdateCart should remove item if quantity is zero`() {
        val user = createUser()
        val product = createProduct()

        cartService.addToCart(user.id, product.id, 2)

        cartService.addOrUpdateCart(
            CartItemRequest(
                userId = user.id,
                productId = product.id,
                quantity = 0,
            ),
        )

        assertTrue(cartRepository.findAllByUser(user).isEmpty())
    }
}
