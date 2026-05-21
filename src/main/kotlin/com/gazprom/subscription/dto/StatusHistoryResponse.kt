package com.gazprom.subscription.dto

import com.gazprom.subscription.entity.SubscriptionStatus
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

@Schema(description = "Запись истории изменения статуса")
data class StatusHistoryResponse(
    val id: Long,
    val oldStatus: SubscriptionStatus?,
    val newStatus: SubscriptionStatus,
    val reason: String?,
    val changedAt: LocalDateTime
)
