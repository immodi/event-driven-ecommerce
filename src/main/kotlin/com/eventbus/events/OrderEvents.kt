package com.eventbus.events

import com.eventbus.Event
import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class OrderCreatedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // orderId
        @param:JsonProperty("userId") val userId: Long,
        @param:JsonProperty("totalAmount") val totalAmount: BigDecimal,
        @param:JsonProperty("status") val status: String = "PENDING",
        @param:JsonProperty("items") val items: List<OrderItemData>,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "order.created"
    }

data class OrderItemData
    @JsonCreator
    constructor(
        @param:JsonProperty("productId") val productId: Long,
        @param:JsonProperty("productName") val productName: String?,
        @param:JsonProperty("quantity") val quantity: Int,
        @param:JsonProperty("price") val price: BigDecimal,
        @param:JsonProperty("subtotal") val subtotal: BigDecimal,
    )

data class OrderPaymentStatusUpdatedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("paymentId") val paymentId: String,
        @param:JsonProperty("oldStatus") val oldStatus: String,
        @param:JsonProperty("newStatus") val newStatus: String,
        @param:JsonProperty("paidAt") val paidAt: Instant?,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "order.payment.status.updated"
    }

data class OrderInventoryStatusUpdatedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("oldStatus") val oldStatus: String,
        @param:JsonProperty("newStatus") val newStatus: String,
        @param:JsonProperty("reservationId") val reservationId: String?,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "order.inventory.status.updated"
    }

data class OrderStatusCheckEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("paymentStatus") val paymentStatus: String,
        @param:JsonProperty("inventoryStatus") val inventoryStatus: String,
        @param:JsonProperty("currentOrderStatus") val currentOrderStatus: String,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "order.status.checked"
    }

data class OrderConfirmedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("totalAmount") val totalAmount: BigDecimal,
        @param:JsonProperty("paymentId") val paymentId: String,
        @param:JsonProperty("reservationId") val reservationId: String,
        @param:JsonProperty("confirmedAt") val confirmedAt: Instant = Instant.now(),
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "order.confirmed"
    }

data class OrderStatusUpdatedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("oldStatus") val oldStatus: String,
        @param:JsonProperty("newStatus") val newStatus: String,
        @param:JsonProperty("reason") val reason: String?,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "order.status.updated"
    }

data class OrderCancelledEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("reason") val reason: String,
        @param:JsonProperty("cancelledBy") val cancelledBy: String,
        @param:JsonProperty("refundInitiated") val refundInitiated: Boolean = false,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "order.cancelled"
    }

data class OrderShippedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("trackingNumber") val trackingNumber: String,
        @param:JsonProperty("carrier") val carrier: String,
        @param:JsonProperty("shippedAt") val shippedAt: Instant = Instant.now(),
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "order.shipped"
    }

data class OrderDeliveredEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("deliveredAt") val deliveredAt: Instant = Instant.now(),
        @param:JsonProperty("signedBy") val signedBy: String?,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "order.delivered"
    }
