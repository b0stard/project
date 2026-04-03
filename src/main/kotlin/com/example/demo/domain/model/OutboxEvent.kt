package com.example.demo.domain.model

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "outbox_events")
class OutboxEvent(

    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "event_type", nullable = false)
    val eventType: String,

    @Column(columnDefinition = "jsonb", nullable = false)
    val payload: String,

    @Column(nullable = false)
    var processed: Boolean = false,

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    fun markProcessed() {
        this.processed = true
    }
}

