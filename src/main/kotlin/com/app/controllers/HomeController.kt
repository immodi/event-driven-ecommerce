package com.app.controllers

import com.product.ProductServiceInterface
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class HomeController(
    private val productService: ProductServiceInterface,
) {
    @GetMapping("/")
    fun home(model: Model): String {
        val featuredProducts = productService.getAllProducts()
        model.addAttribute("featuredProducts", featuredProducts)
        return "home/index"
    }
}
