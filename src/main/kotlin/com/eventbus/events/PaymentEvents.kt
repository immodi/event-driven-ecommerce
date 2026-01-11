package com.eventbus.events

import com.eventbus.Event
import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class PaymentInitiatedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // paymentId
        @param:JsonProperty("orderId") val orderId: String,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("amount") val amount: BigDecimal,
        @param:JsonProperty("paymentMethod") val paymentMethod: String,
        @param:JsonProperty("currency") val currency: String = "USD",
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "payment.initiated"
    }

data class PaymentCompletedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // paymentId
        @param:JsonProperty("orderId") val orderId: Long,
        @param:JsonProperty("userId") val userId: Long,
        @param:JsonProperty("transactionId") val transactionId: String,
        @param:JsonProperty("amount") val amount: BigDecimal,
        @param:JsonProperty("status") val status: String = "PAID",
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "payment.completed"
    }

data class PaymentFailedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // paymentId
        @param:JsonProperty("orderId") val orderId: String,
        @param:JsonProperty("userId") val userId: String,
        @param:JsonProperty("reason") val reason: String,
        @param:JsonProperty("errorCode") val errorCode: String?,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "payment.failed"
    }
