package com.example.demo.dto

import com.example.demo.domain.enum.NotificationType
import java.util.UUID

data class CreateNotificationRequest(
    val userId: UUID,
    val type: NotificationType,
    val message: String
)