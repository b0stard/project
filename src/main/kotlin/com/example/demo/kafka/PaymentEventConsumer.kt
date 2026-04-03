package com.example.demo.kafka

import com.example.demo.dto.PaymentEvent
import com.example.demo.service.NotificationService
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class PaymentEventConsumer(
    private val notificationService: NotificationService
) {

    private val log = LoggerFactory.getLogger(javaClass)
    private val objectMapper = jacksonObjectMapper()

    @KafkaListener(
        topics = ["payment-events"],
        groupId = "notification-group"
    )
    fun consume(message: String) {
        try {
            val event = objectMapper.readValue(message, PaymentEvent::class.java)

            log.info("Received payment event {}", event.paymentId)

            notificationService.processPayment(event)

        } catch (ex: Exception) {
            log.error("Failed to process message: {}", message, ex)
        }
    }
}