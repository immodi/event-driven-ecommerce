package com.eventbus.events

import com.eventbus.Event
import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * Published when an item is added to cart
 */
data class CartItemAddedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // userId
        @param:JsonProperty("productId") val productId: Long,
        @param:JsonProperty("quantity") val quantity: Int,
        @param:JsonProperty("price") val price: BigDecimal,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "cart.item.added"
    }

/**
 * Published when an item is removed from cart
 */
data class CartItemRemovedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // userId
        @param:JsonProperty("productId") val productId: Long,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "cart.item.removed"
    }

/**
 * Published when cart item quantity is updated
 */
data class CartItemQuantityUpdatedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // userId
        @param:JsonProperty("productId") val productId: Long,
        @param:JsonProperty("oldQuantity") val oldQuantity: Int,
        @param:JsonProperty("newQuantity") val newQuantity: Int,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "cart.item.quantity.updated"
    }

/**
 * Published when cart is cleared
 */
data class CartClearedEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // userId
        @param:JsonProperty("clearedAt") val clearedAt: Instant = Instant.now(),
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "cart.cleared"
    }
