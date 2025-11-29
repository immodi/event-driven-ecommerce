package com.product

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class ProductController {
    @GetMapping("/products")
    fun allProductsPage(model: Model): String {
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
            )

        model.addAttribute("products", featuredProducts)
        return "product/products"
    }
}
