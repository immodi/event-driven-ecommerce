package com.eventbus.events

import com.eventbus.Event
import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant
import java.util.UUID

data class UserRegisteredEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // userId
        @param:JsonProperty("email") val email: String,
        @param:JsonProperty("username") val username: String,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "user.registered"
    }

data class UserLoggedInEvent
    @JsonCreator
    constructor(
        @param:JsonProperty("aggregateId") override val aggregateId: Long, // userId
        @param:JsonProperty("ipAddress") val ipAddress: String?,
        @param:JsonProperty("userAgent") val userAgent: String?,
        @param:JsonProperty("eventId") override val eventId: String = UUID.randomUUID().toString(),
        @param:JsonProperty("timestamp") override val timestamp: Instant = Instant.now(),
        @param:JsonProperty("version") override val version: Int = 1,
    ) : Event() {
        override val eventType = "user.logged.in"
    }
