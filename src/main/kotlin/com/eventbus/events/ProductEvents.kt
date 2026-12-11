package com.eventbus.events

import com.eventbus.Event
import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class ProductStockUpdatedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // productId
        @param:JsonProperty("oldStock") val oldStock: Int,
        @param:JsonProperty("newStock") val newStock: Int,
        @param:JsonProperty("reason") val reason: String, // "SALE", "RESTOCK", etc.
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "product.stock.updated"
    }

data class ProductCreatedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // productId
        @param:JsonProperty("name") val name: String,
        @param:JsonProperty("price") val price: BigDecimal,
        @param:JsonProperty("stock") val stock: Int,
        @param:JsonProperty("category") val category: String?,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "product.created"
    }

data class ProductPriceUpdatedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // productId
        @param:JsonProperty("oldPrice") val oldPrice: BigDecimal,
        @param:JsonProperty("newPrice") val newPrice: BigDecimal,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "product.price.updated"
    }

data class LowStockAlertEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // productId
        @param:JsonProperty("productName") val productName: String,
        @param:JsonProperty("currentStock") val currentStock: Int,
        @param:JsonProperty("threshold") val threshold: Int,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "product.low.stock.alert"
    }
