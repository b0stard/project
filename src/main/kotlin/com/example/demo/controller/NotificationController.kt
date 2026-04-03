package com.example.demo.controller

import com.example.demo.domain.enum.NotificationStatus
import com.example.demo.domain.model.Notification
import com.example.demo.dto.CreateNotificationRequest
import com.example.demo.service.NotificationService
import org.springframework.data.domain.Page
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/api/notifications")
class NotificationController(
    private val notificationService: NotificationService
) {


    @GetMapping("/user/{userId}")
    fun getByUserId(
        @PathVariable userId: UUID
    ): List<Notification> {
        return notificationService.findByUserId(userId)
    }


    @GetMapping("/status")
    fun getByStatus(
        @RequestParam status: NotificationStatus
    ): List<Notification> {
        return notificationService.findByStatus(status)
    }


    @GetMapping
    fun getAllPaged(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): Page<Notification> {
        return notificationService.findAllPaged(page, size)
    }


    @PostMapping
    fun create(
        @RequestBody request: CreateNotificationRequest
    ): Notification {
        return notificationService.createNotification(request)
    }


    @PatchMapping("/{id}/status")
    fun updateStatus(
        @PathVariable id: UUID,
        @RequestParam status: NotificationStatus
    ): Map<String, String> {

        notificationService.updateStatus(id, status)

        return mapOf(
            "message" to "Status updated",
            "id" to id.toString()
        )
    }


    @PatchMapping("/{id}/read")
    fun markAsRead(
        @PathVariable id: UUID
    ): Map<String, String> {

        notificationService.markAsRead(id)

        return mapOf(
            "message" to "Notification marked as read",
            "id" to id.toString()
        )
    }


    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: UUID
    ): Map<String, String> {

        notificationService.deleteNotification(id)

        return mapOf(
            "message" to "Notification deleted",
            "id" to id.toString()
        )
    }
}