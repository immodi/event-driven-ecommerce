package com.app

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@SpringBootApplication(scanBasePackages = ["com"])
@EntityScan(
    basePackages = [
        "com.user",
        "com.product",
        "com.order",
        "com.cart",
        "com.payment",
        "com.inventory",
    ],
)
@EnableJpaRepositories(
    basePackages = [
        "com.user",
        "com.product",
        "com.order",
        "com.cart",
        "com.payment",
        "com.inventory",
    ],
)
class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
