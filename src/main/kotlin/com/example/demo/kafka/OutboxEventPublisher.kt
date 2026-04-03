package com.example.demo.kafka

import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class OutboxEventPublisher(
    private val kafkaTemplate: KafkaTemplate<String, String>
) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun publish(topic: String, payload: String) {
        try {
            kafkaTemplate.send(topic, payload)
            log.info("Event sent to topic {}", topic)
        } catch (ex: Exception) {
            log.error("Failed to send event to topic {}", topic, ex)
            throw ex
        }
    }
}