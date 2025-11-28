package com.app.controllers

import com.product.Product
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@Controller
class HomeController {
    @GetMapping("/")
    fun home(model: Model): String {
        val featuredProducts = listOf(
            Product(
                id = 1,
                name = "Wireless Headphones",
                description = "Noise cancelling wireless headphones with premium sound quality",
                price = 149.99,
                originalPrice = 199.99,
                imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?ixlib=rb-1.2.1&auto=format&fit=crop&w=1000&q=80",
                category = "Electronics",
                rating = 4.0,
                reviewCount = 128,
                badge = "sale"
            ),
            Product(
                id = 2,
                name = "Smart Watch Pro",
                description = "Advanced smartwatch with health monitoring features",
                price = 199.99,
                imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?ixlib=rb-1.2.1&auto=format&fit=crop&w=1000&q=80",
                category = "Electronics",
                rating = 5.0,
                reviewCount = 94,
                badge = "new"
            ),
            Product(
                id = 3,
                name = "Designer Backpack",
                description = "Waterproof backpack with laptop compartment",
                price = 89.99,
                originalPrice = 119.99,
                imageUrl = "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?ixlib=rb-1.2.1&auto=format&fit=crop&w=1000&q=80",
                category = "Fashion",
                rating = 4.0,
                reviewCount = 76,
                badge = "sale"
            ),
            Product(
                id = 4,
                name = "Coffee Maker",
                description = "Automatic coffee machine with built-in grinder",
                price = 59.99,
                imageUrl = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?ixlib=rb-1.2.1&auto=format&fit=crop&w=1000&q=80",
                category = "Home",
                rating = 5.0,
                reviewCount = 210,
                badge = "bestseller"
            )
        )

        model.addAttribute("featuredProducts", featuredProducts)
        return "home/index"
    }
}
