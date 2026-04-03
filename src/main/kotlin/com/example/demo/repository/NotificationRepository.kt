package com.example.demo.repository

import com.example.demo.domain.enum.NotificationStatus
import com.example.demo.domain.model.Notification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface NotificationRepository : JpaRepository<Notification, UUID> {

    fun findByUserId(userId: UUID): List<Notification>

    fun findByStatus(status: NotificationStatus): List<Notification>

    fun findByUserIdAndStatus(userId: UUID, status: NotificationStatus): List<Notification>

    @Modifying
    @Query(
        """
        UPDATE Notification n
        SET n.status = :status
        WHERE n.id = :id
        """
    )
    fun updateStatus(id: UUID, status: NotificationStatus): Int
}