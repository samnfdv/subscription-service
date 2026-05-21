package com.gazprom.subscription.scheduler

import com.gazprom.subscription.service.SubscriptionService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

/**
 * Scheduler - задачи которые выполняются по расписанию.
 */
@Component
class SubscriptionScheduler(
    private val subscriptionService: SubscriptionService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    //Каждую минуту проверяем подписки у которых истёк end_date и переводим их в статус EXPIRED.

    @Scheduled(fixedDelay = 60_000)
    fun expireSubscriptions() {
        log.info("Scheduler: проверяем истёкшие подписки...")
        val count = subscriptionService.expireSubscriptions()
        if (count > 0) {
            log.info("Scheduler: переведено в EXPIRED: $count подписок")
        }
    }
}
