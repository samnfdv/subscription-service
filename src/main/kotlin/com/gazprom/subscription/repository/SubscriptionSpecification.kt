package com.gazprom.subscription.repository

import com.gazprom.subscription.entity.Subscription
import com.gazprom.subscription.entity.SubscriptionStatus
import org.springframework.data.jpa.domain.Specification
import java.time.LocalDateTime

/**
 * Динамические фильтры для запросов к таблице подписок.
 * Каждый метод возвращает условие фильтрации, которые комбинируются через buildFilter().
 */
object SubscriptionSpecification {

    fun hasUserId(userId: String?): Specification<Subscription> =
        Specification { root, _, cb ->
            if (userId != null) cb.equal(root.get<String>("userId"), userId)
            else null  // null = нет условия = всё проходит
        }

    fun hasServiceName(serviceName: String?): Specification<Subscription> =
        Specification { root, _, cb ->
            if (serviceName != null) cb.equal(root.get<String>("serviceName"), serviceName)
            else null
        }

    fun hasStatus(status: SubscriptionStatus?): Specification<Subscription> =
        Specification { root, _, cb ->
            if (status != null) cb.equal(root.get<SubscriptionStatus>("status"), status)
            else null
        }

    fun createdAfter(date: LocalDateTime?): Specification<Subscription> =
        Specification { root, _, cb ->
            if (date != null) cb.greaterThanOrEqualTo(root.get("createdAt"), date)
            else null
        }

    fun createdBefore(date: LocalDateTime?): Specification<Subscription> =
        Specification { root, _, cb ->
            if (date != null) cb.lessThanOrEqualTo(root.get("createdAt"), date)
            else null
        }


    fun buildFilter(
        userId: String?,
        serviceName: String?,
        status: SubscriptionStatus?,
        createdFrom: LocalDateTime?,
        createdTo: LocalDateTime?
    ): Specification<Subscription> {
        return listOf(
            hasUserId(userId),
            hasServiceName(serviceName),
            hasStatus(status),
            createdAfter(createdFrom),
            createdBefore(createdTo)
        ).reduce { acc, spec -> acc.and(spec) }
    }
}
