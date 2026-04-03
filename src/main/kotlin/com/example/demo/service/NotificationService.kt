package com.example.demo.service

import com.example.demo.domain.enum.NotificationStatus
import com.example.demo.domain.enum.NotificationType
import com.example.demo.domain.model.Notification
import com.example.demo.domain.model.OutboxEvent
import com.example.demo.dto.CreateNotificationRequest
import com.example.demo.dto.PaymentEvent
import com.example.demo.repository.NotificationRepository
import com.example.demo.repository.OutboxRepository
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val outboxRepository: OutboxRepository,
    private val objectMapper: ObjectMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)


    fun findByUserId(userId: UUID): List<Notification> =
        notificationRepository.findByUserId(userId)

    fun findByStatus(status: NotificationStatus): List<Notification> =
        notificationRepository.findByStatus(status)

    fun findAllPaged(page: Int, size: Int) =
        notificationRepository.findAll(PageRequest.of(page, size))


    @Transactional
    fun createNotification(request: CreateNotificationRequest): Notification {
        val notification = Notification(
            userId = request.userId,
            type = request.type,
            message = request.message,
            status = NotificationStatus.PENDING
        )

        log.info("Creating notification for user {}", request.userId)

        return notificationRepository.save(notification)
    }


    @Transactional
    fun deleteNotification(id: UUID) {
        if (!notificationRepository.existsById(id)) {
            throw IllegalArgumentException("Notification not found: $id")
        }

        notificationRepository.deleteById(id)
        log.info("Deleted notification {}", id)
    }

    // Обновление статуса
    @Transactional
    fun updateStatus(id: UUID, status: NotificationStatus) {
        val updated = notificationRepository.updateStatus(id, status)

        if (updated == 0) {
            throw IllegalArgumentException("Notification не найдено: $id")
        }

        log.info("Обновлен notification {} статуса {}", id, status)
    }

    // Пометить как прочитанное
    fun markAsRead(id: UUID) {
        updateStatus(id, NotificationStatus.SENT)
    }

    //Обработка платежа
    @Transactional
    fun processPayment(event: PaymentEvent) {

        log.info("Processing payment event {}", event.paymentId)

        val type = when (event.status) {
            "SUCCESS" -> NotificationType.PAYMENT_SUCCESS
            "FAILED" -> NotificationType.PAYMENT_FAILED
            else -> throw IllegalArgumentException("Unknown status: ${event.status}")
        }

        val message = when (type) {
            NotificationType.PAYMENT_SUCCESS ->
                "Payment of ${event.amount} ${event.currency} was successful"

            NotificationType.PAYMENT_FAILED ->
                "Payment of ${event.amount} ${event.currency} failed"
        }


        val notification = Notification(
            userId = event.userId,
            type = type,
            message = message,
            status = NotificationStatus.PENDING
        )

        notificationRepository.save(notification)


        val payload = objectMapper.writeValueAsString(
            mapOf(
                "eventId" to UUID.randomUUID(),
                "notificationId" to notification.id,
                "userId" to notification.userId,
                "message" to notification.message,
                "type" to notification.type
            )
        )

        val outboxEvent = OutboxEvent(
            eventType = "NOTIFICATION_CREATED",
            payload = payload
        )

        outboxRepository.save(outboxEvent)

        log.info("Notification created and added to outbox {}", notification.id)
    }
}