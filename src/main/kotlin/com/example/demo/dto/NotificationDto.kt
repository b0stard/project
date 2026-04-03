package com.example.demo.dto

import com.example.demo.domain.enum.NotificationStatus
import com.example.demo.domain.enum.NotificationType
import java.time.LocalDateTime
import java.util.*

data class NotificationDto(
    val id: UUID,
    val userId: UUID,
    val type: NotificationType,
    val message: String,
    val status: NotificationStatus,
    val createdAt: LocalDateTime
)