package com.gazprom.subscription.entity

/**
 * Жизненный цикл подписки:
 *
 *  ACTIVE ---> PAUSED ---> ACTIVE
 *    │           │
 *    ▼           ▼
 * CANCELLED   CANCELLED
 *
 *  Любой статус ---> EXPIRED (только через scheduler, когда истёк end_date)
 *
 *  Из EXPIRED нельзя перейти никуда без продления (создания новой подписки)
 */
enum class SubscriptionStatus {
    ACTIVE,     // подписка активна
    PAUSED,     // подписка приостановлена (можно возобновить)
    CANCELLED,  // подписка отменена (финальный статус)
    EXPIRED;    // подписка истекла по времени (финальный статус)

    /**
     * Проверяет, можно ли перейти из текущего статуса в целевой.
     */
    fun canTransitionTo(target: SubscriptionStatus): Boolean {
        return when (this) {
            ACTIVE    -> target in setOf(PAUSED, CANCELLED, EXPIRED)
            PAUSED    -> target in setOf(ACTIVE, CANCELLED, EXPIRED)
            CANCELLED -> false  // финальный статус
            EXPIRED   -> false  // финальный статус, нужно создавать новую подписку
        }
    }
}
