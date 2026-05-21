package com.gazprom.subscription.entity

import jakarta.persistence.*
import java.time.LocalDateTime

enum class NotificationStatus {
    PENDING, SENT, CANCELLED
}
/**
 * Запланированное уведомление о скором истечении подписки.
 * Создаётся заранее, отправляется по расписанию через scheduler.
 */
@Entity
@Table(name = "subscription_notifications")
class SubscriptionNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    var subscription: Subscription? = null

    @Column(name = "user_id", nullable = false)
    var userId: String = ""

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    var status: NotificationStatus = NotificationStatus.PENDING

    @Column(name = "scheduled_at", nullable = false)
    var scheduledAt: LocalDateTime = LocalDateTime.now()

    @Column(name = "sent_at")
    var sentAt: LocalDateTime? = null

    @Column(name = "message")
    var message: String? = null

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
}
