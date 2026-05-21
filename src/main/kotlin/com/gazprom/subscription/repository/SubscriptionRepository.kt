package com.gazprom.subscription.repository

import com.gazprom.subscription.entity.Subscription
import com.gazprom.subscription.entity.SubscriptionStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

/**
 * Репозиторий для работы с подписками в БД.
 * Содержит методы для фильтрации, поиска истёкших подписок и статистики.
 */
interface SubscriptionRepository : JpaRepository<Subscription, Long>, JpaSpecificationExecutor<Subscription> {

    // Получить все подписки пользователя (активные) - для эндпоинта /active
    fun findByUserIdAndStatus(userId: String, status: SubscriptionStatus, pageable: Pageable): Page<Subscription>

    // Все подписки пользователя
    fun findByUserId(userId: String, pageable: Pageable): Page<Subscription>

    // Найти все истёкшие по дате подписки (для scheduler)
    @Query("""
        SELECT s FROM Subscription s 
        WHERE s.status IN :statuses 
        AND s.endDate < :now
    """)
    fun findExpiredSubscriptions(
        @Param("statuses") statuses: List<SubscriptionStatus>,
        @Param("now") now: LocalDateTime
    ): List<Subscription>

    // Найти подписки, истекающие скоро (для напоминаний)
    @Query("""
        SELECT s FROM Subscription s 
        WHERE s.status = :status 
        AND s.endDate BETWEEN :from AND :to
    """)
    fun findExpiringSoon(
        @Param("status") status: SubscriptionStatus,
        @Param("from") from: LocalDateTime,
        @Param("to") to: LocalDateTime
    ): List<Subscription>

    // Статистика по статусам
    @Query("SELECT s.status, COUNT(s) FROM Subscription s GROUP BY s.status")
    fun countByStatus(): List<Array<Any>>
}
