package com.gazprom.subscription.dto

import com.gazprom.subscription.entity.SubscriptionStatus
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull

@Schema(description = "Запрос на изменение статуса подписки")
data class UpdateStatusRequest(

    @field:NotNull(message = "status обязателен")
    @Schema(description = "Новый статус")
    val status: SubscriptionStatus,

    @Schema(description = "Причина изменения", example = "Пользователь запросил паузу")
    val reason: String? = null
)
