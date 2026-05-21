package com.gazprom.subscription.service

import com.gazprom.subscription.dto.*
import com.gazprom.subscription.entity.Subscription
import com.gazprom.subscription.entity.SubscriptionStatus
import com.gazprom.subscription.entity.SubscriptionStatusHistory
import com.gazprom.subscription.mapper.SubscriptionMapper
import com.gazprom.subscription.repository.SubscriptionRepository
import com.gazprom.subscription.repository.SubscriptionSpecification
import com.opencsv.CSVWriter
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.io.StringWriter
import java.time.LocalDateTime

/**
 * Сервис управления подписками. Содержит всю бизнес-логику:
 * создание, изменение статусов, фильтрацию, экспорт и автоматическое истечение подписок.
 */
@Service
@Transactional
class SubscriptionService(
    // Зависимости внедряются через конструктор (это лучше чем @Autowired на поле)
    private val subscriptionRepository: SubscriptionRepository,
    private val mapper: SubscriptionMapper
) {

    //Создать новую подписку

    fun create(request: CreateSubscriptionRequest): SubscriptionResponse {
        // Валидация дат
        require(request.endDate.isAfter(request.startDate)) {
            "Дата окончания должна быть позже даты начала"
        }
        require(request.endDate.isAfter(LocalDateTime.now())) {
            "Дата окончания уже в прошлом"
        }

        val subscription = Subscription().apply {
            userId = request.userId
            serviceName = request.serviceName
            plan = request.plan
            price = request.price
            currency = request.currency
            startDate = request.startDate
            endDate = request.endDate
            status = SubscriptionStatus.ACTIVE
            createdAt = LocalDateTime.now()
            updatedAt = LocalDateTime.now()
        }

        // Добавляем первую запись в историю
        val historyEntry = SubscriptionStatusHistory().apply {
            this.subscription = subscription
            oldStatus = null
            newStatus = SubscriptionStatus.ACTIVE
            reason = "Подписка создана"
            changedAt = LocalDateTime.now()
        }
        subscription.statusHistory.add(historyEntry)

        val saved = subscriptionRepository.save(subscription)
        return mapper.toResponse(saved, includeHistory = true)
    }

    /**
     * Получить подписку по ID (с историей)
     */
    @Transactional(readOnly = true)  // readOnly = быстрее, не создаёт грязные снапшоты
    fun getById(id: Long): SubscriptionResponse {
        val subscription = findOrThrow(id)
        return mapper.toResponse(subscription, includeHistory = true)
    }

    /**
     * Получить список подписок с фильтрами и пагинацией
     *   GET /subscriptions?page=0&size=10&sort=createdAt,desc
     */
    @Transactional(readOnly = true)
    fun getAll(filter: SubscriptionFilterRequest, pageable: Pageable): Page<SubscriptionResponse> {
        val spec = SubscriptionSpecification.buildFilter(
            userId = filter.userId,
            serviceName = filter.serviceName,
            status = filter.status,
            createdFrom = filter.createdFrom,
            createdTo = filter.createdTo
        )
        return subscriptionRepository.findAll(spec, pageable)
            .map { mapper.toResponse(it) }  // Page.map работает как обычный map
    }

    /**
     * Изменить статус подписки
     */
    fun updateStatus(id: Long, request: UpdateStatusRequest): SubscriptionResponse {
        val subscription = findOrThrow(id)
        val oldStatus = subscription.status
        val newStatus = request.status

        // Проверяем разрешённость перехода через метод в enum
        if (!oldStatus.canTransitionTo(newStatus)) {
            throw IllegalStateException(
                "Нельзя перевести подписку из статуса $oldStatus в $newStatus"
            )
        }

        subscription.status = newStatus
        subscription.updatedAt = LocalDateTime.now()

        // Записываем в историю
        val historyEntry = SubscriptionStatusHistory().apply {
            this.subscription = subscription
            this.oldStatus = oldStatus
            this.newStatus = newStatus
            this.reason = request.reason
            changedAt = LocalDateTime.now()
        }
        subscription.statusHistory.add(historyEntry)

        return mapper.toResponse(subscriptionRepository.save(subscription), includeHistory = true)
    }

    /**
     * Отмена подписки
     */
    fun cancel(id: Long, reason: String? = null): SubscriptionResponse {
        return updateStatus(id, UpdateStatusRequest(SubscriptionStatus.CANCELLED, reason ?: "Отменена пользователем"))
    }

    /**
     * Приостановка подписки
     */
    fun pause(id: Long, reason: String? = null): SubscriptionResponse {
        return updateStatus(id, UpdateStatusRequest(SubscriptionStatus.PAUSED, reason ?: "Приостановлена пользователем"))
    }

    /**
     * Возобновление подписки
     */
    fun resume(id: Long, reason: String? = null): SubscriptionResponse {
        val subscription = findOrThrow(id)

        // Дополнительная проверка: нельзя возобновить если уже истекла по дате
        if (subscription.endDate.isBefore(LocalDateTime.now())) {
            throw IllegalStateException("Нельзя возобновить истёкшую подписку. Создайте новую.")
        }

        return updateStatus(id, UpdateStatusRequest(SubscriptionStatus.ACTIVE, reason ?: "Возобновлена пользователем"))
    }

    /**
     * Активные подписки пользователя
     */
    @Transactional(readOnly = true)
    fun getActiveByUser(userId: String, pageable: Pageable): Page<SubscriptionResponse> {
        return subscriptionRepository
            .findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE, pageable)
            .map { mapper.toResponse(it) }
    }

    /**
     * Статистика
     */
    @Transactional(readOnly = true)
    fun getStats(): SubscriptionStatsResponse {
        val total = subscriptionRepository.count()
        val byStatus = subscriptionRepository.countByStatus()
            .associate { row -> row[0].toString() to (row[1] as Long) }

        return SubscriptionStatsResponse(
            totalCount = total,
            byStatus = byStatus
        )
    }

    /**
     * Экспорт в CSV
     */
    @Transactional(readOnly = true)
    fun exportCsv(): String {
        val subscriptions = subscriptionRepository.findAll()
        val writer = StringWriter()
        val csvWriter = CSVWriter(writer)

        // Заголовок
        csvWriter.writeNext(arrayOf("ID", "User ID", "Service", "Plan", "Status", "Price", "Currency", "Start Date", "End Date", "Created At"))

        // Строки
        subscriptions.forEach { s ->
            csvWriter.writeNext(arrayOf(
                s.id.toString(), s.userId, s.serviceName, s.plan,
                s.status.name, s.price.toString(), s.currency,
                s.startDate.toString(), s.endDate.toString(), s.createdAt.toString()
            ))
        }

        csvWriter.close()
        return writer.toString()
    }

    // ---- Методы для scheduler ----

    /**
     * Перевести истёкшие подписки в статус EXPIRED.
     * Вызывается из SubscriptionScheduler.
     */
    fun expireSubscriptions(): Int {
        val expiredSubs = subscriptionRepository.findExpiredSubscriptions(
            statuses = listOf(SubscriptionStatus.ACTIVE, SubscriptionStatus.PAUSED),
            now = LocalDateTime.now()
        )

        expiredSubs.forEach { subscription ->
            val historyEntry = SubscriptionStatusHistory().apply {
                this.subscription = subscription
                oldStatus = subscription.status
                newStatus = SubscriptionStatus.EXPIRED
                reason = "Автоматически истекла по дате"
                changedAt = LocalDateTime.now()
            }
            subscription.statusHistory.add(historyEntry)
            subscription.status = SubscriptionStatus.EXPIRED
            subscription.updatedAt = LocalDateTime.now()
        }

        subscriptionRepository.saveAll(expiredSubs)
        return expiredSubs.size
    }

    // Вспомогательные методы

    private fun findOrThrow(id: Long): Subscription {
        // orElseThrow в Kotlin через ?: throw
        return subscriptionRepository.findById(id).orElseThrow {
            NoSuchElementException("Подписка с id=$id не найдена")
        }
    }
}
