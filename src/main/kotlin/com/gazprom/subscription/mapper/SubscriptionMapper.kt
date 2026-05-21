package com.gazprom.subscription.mapper

import com.gazprom.subscription.dto.StatusHistoryResponse
import com.gazprom.subscription.dto.SubscriptionResponse
import com.gazprom.subscription.entity.Subscription
import com.gazprom.subscription.entity.SubscriptionStatusHistory
import org.springframework.stereotype.Component

/**
 * Преобразует Entity-объекты в DTO для передачи через API.
 * Отделяет внутреннюю модель БД от внешнего представления данных.
 */
@Component
class SubscriptionMapper {

    fun toResponse(subscription: Subscription, includeHistory: Boolean = false): SubscriptionResponse {
        return SubscriptionResponse(
            id = subscription.id,
            userId = subscription.userId,
            serviceName = subscription.serviceName,
            plan = subscription.plan,
            status = subscription.status,
            price = subscription.price,
            currency = subscription.currency,
            startDate = subscription.startDate,
            endDate = subscription.endDate,
            createdAt = subscription.createdAt,
            updatedAt = subscription.updatedAt,
            // История нужна только при просмотре конкретной подписки, не в списке
            statusHistory = if (includeHistory) {
                subscription.statusHistory.map { toHistoryResponse(it) }
            } else {
                emptyList()
            }
        )
    }

    fun toHistoryResponse(history: SubscriptionStatusHistory): StatusHistoryResponse {
        return StatusHistoryResponse(
            id = history.id,
            oldStatus = history.oldStatus,
            newStatus = history.newStatus,
            reason = history.reason,
            changedAt = history.changedAt
        )
    }
}
