package com.gazprom.subscription.repository

import com.gazprom.subscription.entity.NotificationStatus
import com.gazprom.subscription.entity.SubscriptionNotification
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime
/**
 * Репозиторий для работы с уведомлениями о подписках.
 */
interface SubscriptionNotificationRepository : JpaRepository<SubscriptionNotification, Long> {

    fun findByStatusAndScheduledAtBefore(
        status: NotificationStatus,
        scheduledAt: LocalDateTime
    ): List<SubscriptionNotification>

    fun existsBySubscriptionIdAndStatus(subscriptionId: Long, status: NotificationStatus): Boolean
}
