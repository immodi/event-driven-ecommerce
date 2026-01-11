package com.payment

import com.eventbus.Event
import com.eventbus.events.PaymentCompletedEvent
import com.eventbus.events.PaymentFailedEvent
import com.eventbus.events.PaymentInitiatedEvent
import com.order.OrderServiceInterface
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class PaymentEventListener(
    private val orderService: OrderServiceInterface,
) {
    private val logger = LoggerFactory.getLogger(PaymentEventListener::class.java)

    @KafkaListener(topics = ["payment-events"], groupId = "payment-service-group")
    fun handlePaymentEvent(event: Event) {
        try {
            when (event) {
                is PaymentInitiatedEvent -> handlePaymentInitiated(event)
                is PaymentCompletedEvent -> handlePaymentCompleted(event)
                is PaymentFailedEvent -> handlePaymentFailed(event)
                else -> logger.warn("Unknown payment event type: ${event::class.simpleName}")
            }
        } catch (e: Exception) {
            logger.error("Error processing payment event", e)
        }
    }

    private fun handlePaymentInitiated(event: PaymentInitiatedEvent) {
        logger.info(
            "Processing PaymentInitiated - PaymentId: {}, OrderId: {}, Amount: {}",
            event.aggregateId,
            event.orderId,
            event.amount,
        )
    }

    private fun handlePaymentCompleted(event: PaymentCompletedEvent) {
        logger.info(
            "Processing PaymentCompleted - PaymentId: {}, OrderId: {}, TxId: {}",
            event.aggregateId,
            event.orderId,
            event.transactionId,
        )

        orderService.markFulfilled(event.orderId)
    }

    private fun handlePaymentFailed(event: PaymentFailedEvent) {
        logger.info(
            "Processing PaymentFailed - PaymentId: {}, OrderId: {}, Reason: {}",
            event.aggregateId,
            event.orderId,
            event.reason,
        )
    }
}
