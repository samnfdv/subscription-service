package com.gazprom.subscription.dto

import com.gazprom.subscription.entity.SubscriptionStatus
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.time.LocalDateTime

@Schema(description = "Данные подписки")
data class SubscriptionResponse(
    val id: Long,
    val userId: String,
    val serviceName: String,
    val plan: String,
    val status: SubscriptionStatus,
    val price: BigDecimal,
    val currency: String,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val statusHistory: List<StatusHistoryResponse> = emptyList()
)
