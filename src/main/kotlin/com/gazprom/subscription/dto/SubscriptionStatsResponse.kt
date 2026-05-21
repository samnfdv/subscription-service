package com.gazprom.subscription.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Статистика по подпискам")
data class SubscriptionStatsResponse(
    val totalCount: Long,
    val byStatus: Map<String, Long>
)
