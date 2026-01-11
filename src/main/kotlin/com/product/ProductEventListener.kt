package com.product

import com.eventbus.Event
import com.eventbus.events.LowStockAlertEvent
import com.eventbus.events.ProductCreatedEvent
import com.eventbus.events.ProductPriceUpdatedEvent
import com.eventbus.events.ProductStockUpdatedEvent
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class ProductEventListener {
    private val logger = LoggerFactory.getLogger(ProductEventListener::class.java)

    @KafkaListener(topics = ["product-events"], groupId = "product-service-group")
    fun handleProductEvent(event: Event) {
        try {
            when (event) {
                is ProductStockUpdatedEvent -> handleProductStockUpdated(event)
                is ProductCreatedEvent -> handleProductCreated(event)
                is ProductPriceUpdatedEvent -> handleProductPriceUpdated(event)
                is LowStockAlertEvent -> handleLowStockAlert(event)
                else -> logger.warn("Unknown product event type: ${event::class.simpleName}")
            }
        } catch (e: Exception) {
            logger.error("Error processing product event", e)
        }
    }

    private fun handleProductStockUpdated(event: ProductStockUpdatedEvent) {
        logger.info(
            "Processing ProductStockUpdated - ProductId: {}, {} -> {}, Reason: {}",
            event.aggregateId,
            event.oldStock,
            event.newStock,
            event.reason,
        )
    }

    private fun handleProductCreated(event: ProductCreatedEvent) {
        logger.info(
            "Processing ProductCreated - ProductId: {}, Name: {}, Price: {}",
            event.aggregateId,
            event.name,
            event.price,
        )
    }

    private fun handleProductPriceUpdated(event: ProductPriceUpdatedEvent) {
        logger.info(
            "Processing ProductPriceUpdated - ProductId: {}, {} -> {}",
            event.aggregateId,
            event.oldPrice,
            event.newPrice,
        )
    }

    private fun handleLowStockAlert(event: LowStockAlertEvent) {
        logger.warn(
            "LOW STOCK ALERT - Product: {} ({}), Current: {}, Threshold: {}",
            event.productName,
            event.aggregateId,
            event.currentStock,
            event.threshold,
        )
    }
}
