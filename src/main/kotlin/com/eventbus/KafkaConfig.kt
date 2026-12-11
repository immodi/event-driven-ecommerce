package com.eventbus

import org.apache.kafka.clients.admin.NewTopic
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.common.serialization.LongSerializer
import org.apache.kafka.common.serialization.StringDeserializer
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.annotation.EnableKafka
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory
import org.springframework.kafka.config.TopicBuilder
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.kafka.core.DefaultKafkaProducerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.core.ProducerFactory
import org.springframework.kafka.support.serializer.JsonDeserializer
import org.springframework.kafka.support.serializer.JsonSerializer

@Configuration
@EnableKafka
class KafkaConfig {
    @Value("\${spring.kafka.bootstrap-servers:\${KAFKA_URL:?KAFKA_URL or spring.kafka.bootstrap-servers must be set}}")
    private lateinit var bootstrapServers: String

    @Value("\${spring.kafka.consumer.group-id:ecommerce-group}")
    private lateinit var groupId: String

    @Bean
    fun producerFactory(): ProducerFactory<Long, Any> {
        val config =
            mapOf(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrapServers,
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG to LongSerializer::class.java,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG to JsonSerializer::class.java,
                ProducerConfig.ACKS_CONFIG to "all",
                ProducerConfig.RETRIES_CONFIG to 3,
                ProducerConfig.LINGER_MS_CONFIG to 10,
                ProducerConfig.COMPRESSION_TYPE_CONFIG to "snappy",
                ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG to true,
            )
        return DefaultKafkaProducerFactory(config)
    }

    @Bean
    fun kafkaTemplate(): KafkaTemplate<Long, Any> = KafkaTemplate(producerFactory())

    @Bean
    fun consumerFactory(): ConsumerFactory<String, Any> {
        val config =
            mapOf(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrapServers,
                ConsumerConfig.GROUP_ID_CONFIG to groupId,
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to JsonDeserializer::class.java,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG to "earliest",
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG to false,
                JsonDeserializer.TRUSTED_PACKAGES to "com.eventbus.events",
            )
        return DefaultKafkaConsumerFactory(config, StringDeserializer(), JsonDeserializer(Any::class.java))
    }

    @Bean
    fun kafkaListenerContainerFactory(): ConcurrentKafkaListenerContainerFactory<String, Any> {
        val factory = ConcurrentKafkaListenerContainerFactory<String, Any>()
        factory.consumerFactory = consumerFactory()
        factory.setConcurrency(3)
        return factory
    }

    @Bean
    fun orderEventsTopic(): NewTopic =
        TopicBuilder
            .name("order-events")
            .partitions(3)
            .replicas(1)
            .build()

    @Bean
    fun paymentEventsTopic(): NewTopic =
        TopicBuilder
            .name("payment-events")
            .partitions(3)
            .replicas(1)
            .build()

    @Bean
    fun cartEventsTopic(): NewTopic =
        TopicBuilder
            .name("cart-events")
            .partitions(3)
            .replicas(1)
            .build()

    @Bean
    fun productEventsTopic(): NewTopic =
        TopicBuilder
            .name("product-events")
            .partitions(3)
            .replicas(1)
            .build()

    @Bean
    fun userEventsTopic(): NewTopic =
        TopicBuilder
            .name("user-events")
            .partitions(3)
            .replicas(1)
            .build()
}
