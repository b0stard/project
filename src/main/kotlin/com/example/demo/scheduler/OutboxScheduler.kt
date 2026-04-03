package com.example.demo.scheduler

import com.example.demo.repository.OutboxRepository

import jakarta.transaction.Transactional
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class OutboxScheduler(
    private val outboxRepository: OutboxRepository,
    private val kafkaTemplate: KafkaTemplate<String, String>
) {

    companion object {
        private val log: Logger = LoggerFactory.getLogger(OutboxScheduler::class.java)
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    fun publishOutboxEvents() {
        //поиск 50 необработанных событий
        val events = outboxRepository.findUnprocessed(limit = 50)
        if (events.isEmpty()) {
            log.info("No outbox events to process")
            return
        }
        // 2. Блокируем их, чтобы другой scheduler их не взял (пессимистическая блокировка)
        val lockedEvents = outboxRepository.lockByIds(events.map { it.id })

        lockedEvents.forEach { event ->
            try {
                kafkaTemplate.send("notification-events", event.payload)
                event.markProcessed()
                log.info("Successfully sent outbox event {}", event.id)
            } catch (ex: Exception) {
                log.error("Failed to send outbox event {}", event.id, ex)
            }
        }

        outboxRepository.saveAll(lockedEvents)
    }
}