package com.gazprom.subscription.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDateTime

@Schema(description = "Запрос на создание подписки")
data class CreateSubscriptionRequest(

    @field:NotBlank(message = "userId не может быть пустым")
    @Schema(description = "ID пользователя", example = "user-123")
    val userId: String,

    @field:NotBlank(message = "serviceName не может быть пустым")
    @Schema(description = "Название сервиса", example = "Газпром TV")
    val serviceName: String,

    @field:NotBlank(message = "plan не может быть пустым")
    @Schema(description = "Тариф", example = "PREMIUM")
    val plan: String,

    @field:DecimalMin(value = "0.0", message = "Цена не может быть отрицательной")
    @Schema(description = "Стоимость", example = "299.99")
    val price: BigDecimal,

    @Schema(description = "Валюта", example = "RUB")
    val currency: String = "RUB",

    @field:NotNull(message = "startDate обязательна")
    @Schema(description = "Дата начала", example = "2024-01-01T00:00:00")
    val startDate: LocalDateTime,

    @field:NotNull(message = "endDate обязательна")
    @Schema(description = "Дата окончания", example = "2025-01-01T00:00:00")
    val endDate: LocalDateTime
)
