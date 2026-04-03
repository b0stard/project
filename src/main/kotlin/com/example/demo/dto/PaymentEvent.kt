package com.example.demo.dto

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class PaymentEvent(
    val paymentId: UUID,
    val userId: UUID,
    val amount: BigDecimal,
    val currency: String,
    val status: String,
    val createdAt: LocalDateTime
)