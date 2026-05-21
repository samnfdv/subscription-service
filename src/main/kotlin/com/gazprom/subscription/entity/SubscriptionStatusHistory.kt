package com.gazprom.subscription.entity

import jakarta.persistence.*
import java.time.LocalDateTime
/**
 * Запись об изменении статуса подписки.
 * Хранит предыдущий и новый статус, причину и время изменения.
 */
@Entity
@Table(name = "subscription_status_history")
class SubscriptionStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    var subscription: Subscription? = null

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status")
    var oldStatus: SubscriptionStatus? = null

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    var newStatus: SubscriptionStatus = SubscriptionStatus.ACTIVE

    @Column(name = "reason")
    var reason: String? = null

    @Column(name = "changed_at", nullable = false)
    var changedAt: LocalDateTime = LocalDateTime.now()
}
