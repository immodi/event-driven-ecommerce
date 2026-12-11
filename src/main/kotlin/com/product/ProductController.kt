package com.product

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/products")
class ProductController(
    private val productService: ProductServiceInterface,
) {
    @GetMapping
    fun allProductsPage(model: Model): String {
        val products = productService.getAllProducts()
        model.addAttribute("products", products)
        return "product/products"
    }

    @GetMapping("/search")
    fun productSearch(
        @RequestParam(required = false) name: String?,
        model: Model,
    ): String {
        val products =
            if (name.isNullOrBlank()) {
                productService.getAllProducts()
            } else {
                productService.searchProducts(name)
            }
        model.addAttribute("products", products)
        model.addAttribute("searchTerm", name ?: "")
        return "product/search"
    }

    @GetMapping("/random")
    fun addRandomProduct(redirectAttributes: RedirectAttributes): String {
        val randomProduct = productService.addRandomProduct()
        redirectAttributes.addFlashAttribute(
            "success",
            "Random product '${randomProduct.name}' added successfully!",
        )
        return "redirect:/products"
    }
}
