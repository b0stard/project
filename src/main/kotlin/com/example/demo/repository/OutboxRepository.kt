package com.example.demo.repository

import com.example.demo.domain.model.OutboxEvent
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface OutboxRepository : JpaRepository<OutboxEvent, UUID> {

    @Query(
        value = """
        SELECT * FROM outbox_events 
        WHERE processed = false 
        ORDER BY created_at 
        LIMIT :limit
        """,
        nativeQuery = true
    )
    fun findUnprocessed(limit: Int = 100): List<OutboxEvent>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
        "SELECT o FROM OutboxEvent o WHERE o.id IN :ids"
    )
    fun lockByIds(ids: List<UUID>): List<OutboxEvent>
}