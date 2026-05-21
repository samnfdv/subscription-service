package com.gazprom.subscription.controller

import com.gazprom.subscription.dto.*
import com.gazprom.subscription.entity.SubscriptionStatus
import com.gazprom.subscription.service.SubscriptionService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime
/**
 * REST-контроллер для управления подписками.
 * Обрабатывает HTTP-запросы и делегирует бизнес-логику в SubscriptionService.
 */
@RestController
@RequestMapping("/api/v1/subscriptions")
@Tag(name = "Подписки", description = "Управление пользовательскими подписками")
class SubscriptionController(
    private val subscriptionService: SubscriptionService
) {

    /**
     * POST /api/v1/subscriptions
     * Создать новую подписку
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)  // 201 Created вместо 200 OK
    @Operation(summary = "Создать подписку")
    fun create(
        @Valid @RequestBody request: CreateSubscriptionRequest
    ): SubscriptionResponse {
        return subscriptionService.create(request)
    }

    /**
     * GET /api/v1/subscriptions/{id}
     * Получить подписку по ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Получить подписку по ID")
    fun getById(
        @Parameter(description = "ID подписки") @PathVariable id: Long
    ): SubscriptionResponse {
        return subscriptionService.getById(id)
    }

    /**
     * GET /api/v1/subscriptions
     * Список подписок с фильтрами и пагинацией
     * Все параметры опциональны  можно вызвать GET /api/v1/subscriptions без ничего
     * Пагинация через query-параметры:
     *   ?page=0&size=10&sort=createdAt,desc
     */
    @GetMapping
    @Operation(summary = "Получить список подписок с фильтрами")
    fun getAll(
        @Parameter(description = "Фильтр по пользователю") @RequestParam(required = false) userId: String?,
        @Parameter(description = "Фильтр по сервису") @RequestParam(required = false) serviceName: String?,
        @Parameter(description = "Фильтр по статусу") @RequestParam(required = false) status: SubscriptionStatus?,
        @Parameter(description = "Дата создания от") @RequestParam(required = false) createdFrom: LocalDateTime?,
        @Parameter(description = "Дата создания до") @RequestParam(required = false) createdTo: LocalDateTime?,
        @PageableDefault(size = 20, sort = ["createdAt"], direction = Sort.Direction.DESC) pageable: Pageable
    ): Page<SubscriptionResponse> {
        val filter = SubscriptionFilterRequest(userId, serviceName, status, createdFrom, createdTo)
        return subscriptionService.getAll(filter, pageable)
    }

    /**
     * PATCH /api/v1/subscriptions/{id}/status
     * Изменить статус подписки
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Изменить статус подписки")
    fun updateStatus(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateStatusRequest
    ): SubscriptionResponse {
        return subscriptionService.updateStatus(id, request)
    }

    /**
     * DELETE /api/v1/subscriptions/{id}
     * Отмена подписки
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Отменить подписку")
    fun cancel(
        @PathVariable id: Long,
        @Parameter(description = "Причина отмены") @RequestParam(required = false) reason: String?
    ): SubscriptionResponse {
        return subscriptionService.cancel(id, reason)
    }

    /**
     * POST /api/v1/subscriptions/{id}/pause
     * Приостановить подписку
     */
    @PostMapping("/{id}/pause")
    @Operation(summary = "Приостановить подписку")
    fun pause(
        @PathVariable id: Long,
        @RequestParam(required = false) reason: String?
    ): SubscriptionResponse {
        return subscriptionService.pause(id, reason)
    }

    /**
     * POST /api/v1/subscriptions/{id}/resume
     * Возобновить подписку
     */
    @PostMapping("/{id}/resume")
    @Operation(summary = "Возобновить подписку")
    fun resume(
        @PathVariable id: Long,
        @RequestParam(required = false) reason: String?
    ): SubscriptionResponse {
        return subscriptionService.resume(id, reason)
    }

    /**
     * GET /api/v1/subscriptions/active?userId=user-123
     * Активные подписки пользователя
     */
    @GetMapping("/active")
    @Operation(summary = "Получить активные подписки пользователя")
    fun getActiveByUser(
        @RequestParam userId: String,
        @PageableDefault(size = 20) pageable: Pageable
    ): Page<SubscriptionResponse> {
        return subscriptionService.getActiveByUser(userId, pageable)
    }

    /**
     * GET /api/v1/subscriptions/stats
     * Статистика
     */
    @GetMapping("/stats")
    @Operation(summary = "Статистика по подпискам")
    fun getStats(): SubscriptionStatsResponse {
        return subscriptionService.getStats()
    }

    /**
     * GET /api/v1/subscriptions/export/csv
     * Экспорт в CSV
     */
    @GetMapping("/export/csv")
    @Operation(summary = "Экспортировать подписки в CSV")
    fun exportCsv(): ResponseEntity<String> {
        val csv = subscriptionService.exportCsv()
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"subscriptions.csv\"")
            .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
            .body(csv)
    }
}
