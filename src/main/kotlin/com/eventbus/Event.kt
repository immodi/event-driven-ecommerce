package com.eventbus

import com.fasterxml.jackson.annotation.JsonTypeInfo
import java.time.Instant
import java.util.UUID

interface DomainEvent {
    val eventId: String
    val eventType: String
    val timestamp: Instant
    val aggregateId: Long
    val version: Int
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "eventType")
abstract class Event(
    override val eventId: String = UUID.randomUUID().toString(),
    override val timestamp: Instant = Instant.now(),
    override val version: Int = 1,
) : DomainEvent
