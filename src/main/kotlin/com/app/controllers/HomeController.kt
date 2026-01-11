package com.app.controllers

import com.product.Product
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class HomeController {
    @GetMapping("/")
    fun home(model: Model): String {
        val featuredProducts =
            listOf(
                Product(
                    id = 1,
                    name = "Wireless Headphones",
                    description = "Noise cancelling wireless headphones with premium sound quality",
                    price = 149.99,
                    originalPrice = 199.99,
                    imageUrl = "",
                    category = "Electronics",
                ),
                Product(
                    id = 2,
                    name = "Smart Watch Pro",
                    description = "Advanced smartwatch with health monitoring features",
                    price = 199.99,
                    imageUrl = "",
                    category = "Electronics",
                ),
                Product(
                    id = 3,
                    name = "Designer Backpack",
                    description = "Waterproof backpack with laptop compartment",
                    price = 89.99,
                    originalPrice = 119.99,
                    imageUrl = "",
                    category = "Fashion",
                ),
                Product(
                    id = 4,
                    name = "Coffee Maker",
                    description = "Automatic coffee machine with built-in grinder",
                    price = 59.99,
                    imageUrl = "",
                    category = "Home",
                ),
            )

        model.addAttribute("featuredProducts", featuredProducts)
        return "home/index"
    }
}
