package com.eventbus

import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
@Primary
class KafkaEventBus(
    private val kafkaTemplate: KafkaTemplate<Long, Any>,
) : EventBus {
    private val logger = LoggerFactory.getLogger(KafkaEventBus::class.java)

    override fun publish(
        topic: String,
        event: DomainEvent,
    ) {
        try {
            val result = kafkaTemplate.send(topic, event.aggregateId, event).get()
            logger.info(
                "Event published successfully - Topic: {}, EventType: {}, EventId: {}, Partition: {}",
                topic,
                event.eventType,
                event.eventId,
                result.recordMetadata.partition(),
            )
        } catch (e: Exception) {
            logger.error("Failed to publish event - Topic: {}, EventType: {}", topic, event.eventType, e)
            throw EventPublishException("Failed to publish event to topic $topic", e)
        }
    }

    override fun publishAsync(
        topic: String,
        event: DomainEvent,
    ) {
        kafkaTemplate.send(topic, event.aggregateId, event).whenComplete { result, ex ->
            if (ex != null) {
                logger.error(
                    "Failed to publish event asynchronously - Topic: {}, EventType: {}",
                    topic,
                    event.eventType,
                    ex,
                )
            } else {
                logger.debug(
                    "Event published asynchronously - Topic: {}, EventType: {}, Partition: {}",
                    topic,
                    event.eventType,
                    result.recordMetadata.partition(),
                )
            }
        }
    }
}

class EventPublishException(
    message: String,
    cause: Throwable,
) : RuntimeException(message, cause)
