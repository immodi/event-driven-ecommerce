package com.order

import com.eventbus.Event
import com.eventbus.events.OrderCancelledEvent
import com.eventbus.events.OrderConfirmedEvent
import com.eventbus.events.OrderCreatedEvent
import com.eventbus.events.OrderDeliveredEvent
import com.eventbus.events.OrderInventoryStatusUpdatedEvent
import com.eventbus.events.OrderPaymentStatusUpdatedEvent
import com.eventbus.events.OrderShippedEvent
import com.eventbus.events.OrderStatusCheckEvent
import com.eventbus.events.OrderStatusUpdatedEvent
import com.user.UserServiceInterface
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class OrderEventListener(
    private val orderService: OrderServiceInterface,
    private val userService: UserServiceInterface,
) {
    private val logger = LoggerFactory.getLogger(OrderEventListener::class.java)

    @KafkaListener(topics = ["order-events"], groupId = "order-service-group")
    fun handleOrderEvent(event: Event) {
        try {
            when (event) {
                is OrderCreatedEvent -> handleOrderCreated(event)
                is OrderPaymentStatusUpdatedEvent -> handleOrderPaymentStatusUpdated(event)
                is OrderInventoryStatusUpdatedEvent -> handleOrderInventoryStatusUpdated(event)
                is OrderStatusCheckEvent -> handleOrderStatusCheck(event)
                is OrderConfirmedEvent -> handleOrderConfirmed(event)
                is OrderStatusUpdatedEvent -> handleOrderStatusUpdated(event)
                is OrderCancelledEvent -> handleOrderCancelled(event)
                is OrderShippedEvent -> handleOrderShipped(event)
                is OrderDeliveredEvent -> handleOrderDelivered(event)
                else -> logger.warn("Unknown order event type: ${event::class.simpleName}")
            }
        } catch (e: Exception) {
            logger.error("Error processing order event", e)
        }
    }

    private fun handleOrderCreated(event: OrderCreatedEvent) {
        logger.info(
            "Processing OrderCreated - OrderId: {}, UserId: {}, Status: {}, Amount: {}",
            event.aggregateId,
            event.userId,
            event.status,
            event.totalAmount,
        )

        val user = userService.getUserById(event.userId)

        orderService.createOrder(user, event.items)
    }

    private fun handleOrderPaymentStatusUpdated(event: OrderPaymentStatusUpdatedEvent) {
        logger.info(
            "Processing OrderPaymentStatusUpdated - OrderId: {}, Status: {} -> {}",
            event.aggregateId,
            event.oldStatus,
            event.newStatus,
        )
    }

    private fun handleOrderInventoryStatusUpdated(event: OrderInventoryStatusUpdatedEvent) {
        logger.info(
            "Processing OrderInventoryStatusUpdated - OrderId: {}, Status: {} -> {}",
            event.aggregateId,
            event.oldStatus,
            event.newStatus,
        )
    }

    private fun handleOrderStatusCheck(event: OrderStatusCheckEvent) {
        logger.info(
            "Processing OrderStatusCheck - OrderId: {}, Payment: {}, Inventory: {}",
            event.aggregateId,
            event.paymentStatus,
            event.inventoryStatus,
        )
    }

    private fun handleOrderConfirmed(event: OrderConfirmedEvent) {
        logger.info(
            "Processing OrderConfirmed - OrderId: {}, UserId: {}, Amount: {}",
            event.aggregateId,
            event.userId,
            event.totalAmount,
        )
    }

    private fun handleOrderStatusUpdated(event: OrderStatusUpdatedEvent) {
        logger.info(
            "Processing OrderStatusUpdated - OrderId: {}, {} -> {}, Reason: {}",
            event.aggregateId,
            event.oldStatus,
            event.newStatus,
            event.reason,
        )
    }

    private fun handleOrderCancelled(event: OrderCancelledEvent) {
        logger.info(
            "Processing OrderCancelled - OrderId: {}, Reason: {}, By: {}",
            event.aggregateId,
            event.reason,
            event.cancelledBy,
        )
    }

    private fun handleOrderShipped(event: OrderShippedEvent) {
        logger.info(
            "Processing OrderShipped - OrderId: {}, Tracking: {}, Carrier: {}",
            event.aggregateId,
            event.trackingNumber,
            event.carrier,
        )
    }

    private fun handleOrderDelivered(event: OrderDeliveredEvent) {
        logger.info(
            "Processing OrderDelivered - OrderId: {}, SignedBy: {}",
            event.aggregateId,
            event.signedBy,
        )
    }
}
