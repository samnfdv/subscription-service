package com.gazprom.subscription.dto

import com.gazprom.subscription.entity.SubscriptionStatus
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

@Schema(description = "Параметры фильтрации подписок")
data class SubscriptionFilterRequest(

    @Schema(description = "Фильтр по пользователю", example = "user-123")
    val userId: String? = null,

    @Schema(description = "Фильтр по сервису", example = "Газпром TV")
    val serviceName: String? = null,

    @Schema(description = "Фильтр по статусу")
    val status: SubscriptionStatus? = null,

    @Schema(description = "Дата создания от", example = "2024-01-01T00:00:00")
    val createdFrom: LocalDateTime? = null,

    @Schema(description = "Дата создания до", example = "2024-12-31T23:59:59")
    val createdTo: LocalDateTime? = null
)
