package com.cart

import com.app.util.UserSessionUtil
import com.cart.dto.CartItemRequest
import com.cart.dto.CartItemResponse
import com.order.OrderServiceInterface
import com.payment.StripeService
import com.user.util.JwtTokenUtil
import jakarta.servlet.http.HttpSession
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.ui.set
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/cart")
class CartController(
    private val cartService: CartServiceInterface,
    private val orderService: OrderServiceInterface,
    private val stripeService: StripeService,
    private val jwtTokenUtil: JwtTokenUtil,
) {
    private val userSessionUtil = UserSessionUtil(jwtTokenUtil)

    @GetMapping
    fun viewCart(
        session: HttpSession,
        model: Model,
        redirectAttributes: RedirectAttributes,
    ): String {
        val sessionToken = userSessionUtil.getSessionToken(session)
        if (sessionToken.isNullOrBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please log in first")
            return "redirect:/users/login"
        }

        return try {
            val userId = jwtTokenUtil.getUserIdFromToken(sessionToken)
            val pendingOrder = orderService.findPendingOrder(userId)
            if (pendingOrder != null) {
                val items = orderService.getOrderItems(pendingOrder.id)
                if (items != null) {
                    val stripeUrl = stripeService.createCheckoutSession(pendingOrder, items)
                    return "redirect:$stripeUrl"
                }
            }

            val cartItems: List<CartItemResponse> = cartService.getCartItems(userId)
            val totalPrice = cartItems.sumOf { it.price * it.quantity }

            model.addAttribute("cartItems", cartItems)
            model.addAttribute("totalPrice", totalPrice)
            model["pageTitle"] = "Your Cart"

            "cart/cart_view"
        } catch (e: Exception) {
            println(e)
            userSessionUtil.clearSession(session)
            redirectAttributes.addFlashAttribute("error", "Session expired. Please log in again.")
            "redirect:/users/login"
        }
    }

    @PostMapping("/add")
    fun addToCart(
        session: HttpSession,
        @RequestParam productId: Long,
        @RequestParam quantity: Int,
        redirectAttributes: RedirectAttributes,
    ): String {
        val sessionToken = userSessionUtil.getSessionToken(session)
        if (sessionToken.isNullOrBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please log in first")
            return "redirect:/users/login"
        }

        return try {
            val userId = jwtTokenUtil.getUserIdFromToken(sessionToken)
            val request = CartItemRequest(userId = userId, productId = productId, quantity = quantity)

            cartService.addToCart(request.userId, request.productId, request.quantity ?: 1)

            redirectAttributes.addFlashAttribute("success", "Product added to cart.")
            "redirect:/cart"
        } catch (e: Exception) {
            print("exception: ")
            println(e)
            redirectAttributes.addFlashAttribute("error", e.message ?: "Failed to add product.")
            "redirect:/cart"
        }
    }

    @PostMapping("/update")
    fun updateCartItem(
        session: HttpSession,
        @RequestParam productId: Long,
        @RequestParam quantity: Int,
        redirectAttributes: RedirectAttributes,
    ): String {
        val sessionToken = userSessionUtil.getSessionToken(session)
        if (sessionToken.isNullOrBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please log in first")
            return "redirect:/users/login"
        }

        return try {
            val userId = jwtTokenUtil.getUserIdFromToken(sessionToken)
            val request = CartItemRequest(userId = userId, productId = productId, quantity = quantity)
            cartService.addOrUpdateCart(request)

            redirectAttributes.addFlashAttribute("success", "Cart updated successfully.")
            "redirect:/cart"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("error", e.message ?: "Failed to update cart.")
            "redirect:/cart"
        }
    }

    @PostMapping("/remove")
    fun removeCartItem(
        session: HttpSession,
        @RequestParam productId: Long,
        redirectAttributes: RedirectAttributes,
    ): String {
        val sessionToken = userSessionUtil.getSessionToken(session)
        if (sessionToken.isNullOrBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please log in first")
            return "redirect:/users/login"
        }

        return try {
            val userId = jwtTokenUtil.getUserIdFromToken(sessionToken)
            val request = CartItemRequest(userId = userId, productId = productId)
            cartService.addOrUpdateCart(request)

            redirectAttributes.addFlashAttribute("success", "Product removed from cart.")
            "redirect:/cart"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("error", e.message ?: "Failed to remove product.")
            "redirect:/cart"
        }
    }

    @PostMapping("/clear")
    fun clearCart(
        session: HttpSession,
        redirectAttributes: RedirectAttributes,
    ): String {
        val sessionToken = userSessionUtil.getSessionToken(session)
        if (sessionToken.isNullOrBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please log in first")
            return "redirect:/users/login"
        }

        return try {
            val userId = jwtTokenUtil.getUserIdFromToken(sessionToken)
            cartService.clearCart(userId)

            redirectAttributes.addFlashAttribute("success", "Cart cleared successfully.")
            "redirect:/cart"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("error", e.message ?: "Failed to clear cart.")
            "redirect:/cart"
        }
    }

    @GetMapping("/checkout")
    fun checkoutCart(
        session: HttpSession,
        redirectAttributes: RedirectAttributes,
    ): String {
        val token = userSessionUtil.getSessionToken(session)
        if (token.isNullOrBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please log in first")
            return "redirect:/users/login"
        }

        return try {
            val userId = jwtTokenUtil.getUserIdFromToken(token)

            cartService.checkoutCart(userId)

            redirectAttributes.addFlashAttribute(
                "success",
                "Redirecting to payment…",
            )
            "redirect:/cart"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute(
                "error",
                e.message ?: "Failed to checkout cart.",
            )
            "redirect:/cart"
        }
    }
}
