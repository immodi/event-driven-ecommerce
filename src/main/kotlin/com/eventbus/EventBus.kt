package com.eventbus

interface EventBus {
    fun publish(
        topic: String,
        event: DomainEvent,
    )

    fun publishAsync(
        topic: String,
        event: DomainEvent,
    )
}
