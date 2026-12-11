package com.cart

import com.eventbus.Event
import com.eventbus.events.CartClearedEvent
import com.eventbus.events.CartItemAddedEvent
import com.eventbus.events.CartItemQuantityUpdatedEvent
import com.eventbus.events.CartItemRemovedEvent
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class CartEventListener {
    private val logger = LoggerFactory.getLogger(CartEventListener::class.java)

    @KafkaListener(topics = ["cart-events"], groupId = "cart-service-group")
    fun handleCartEvent(event: Event) {
        try {
            when (event) {
                is CartItemAddedEvent -> handleCartItemAdded(event)
                is CartItemRemovedEvent -> handleCartItemRemoved(event)
                is CartItemQuantityUpdatedEvent -> handleCartItemQuantityUpdated(event)
                is CartClearedEvent -> handleCartCleared(event)
                else -> logger.warn("Unknown cart event type: ${event::class.simpleName}")
            }
        } catch (e: Exception) {
            logger.error("Error processing cart event", e)
        }
    }

    private fun handleCartItemAdded(event: CartItemAddedEvent) {
        logger.info(
            "Processing CartItemAdded - UserId: {}, ProductId: {}, Qty: {}, Price: {}",
            event.aggregateId,
            event.productId,
            event.quantity,
            event.price,
        )
    }

    private fun handleCartItemRemoved(event: CartItemRemovedEvent) {
        logger.info(
            "Processing CartItemRemoved - UserId: {}, ProductId: {}",
            event.aggregateId,
            event.productId,
        )
    }

    private fun handleCartItemQuantityUpdated(event: CartItemQuantityUpdatedEvent) {
        logger.info(
            "Processing CartItemQuantityUpdated - UserId: {}, ProductId: {}, {} -> {}",
            event.aggregateId,
            event.productId,
            event.oldQuantity,
            event.newQuantity,
        )
    }

    private fun handleCartCleared(event: CartClearedEvent) {
        logger.info(
            "Processing CartCleared - UserId: {}, At: {}",
            event.aggregateId,
            event.clearedAt,
        )
    }
}
