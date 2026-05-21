package com.gazprom.subscription.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Основная сущность это подписка пользователя на сервис.
 */
@Entity
@Table(name = "subscriptions")
class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0

    @Column(name = "user_id", nullable = false)
    var userId: String = ""

    @Column(name = "service_name", nullable = false)
    var serviceName: String = ""

    @Column(name = "plan", nullable = false)
    var plan: String = ""

    @Enumerated(EnumType.STRING)  // хранить статус как строку "ACTIVE", не как "0"
    @Column(name = "status", nullable = false)
    var status: SubscriptionStatus = SubscriptionStatus.ACTIVE

    @Column(name = "price", nullable = false)
    var price: BigDecimal = BigDecimal.ZERO

    @Column(name = "currency", nullable = false)
    var currency: String = "RUB"

    @Column(name = "start_date", nullable = false)
    var startDate: LocalDateTime = LocalDateTime.now()

    @Column(name = "end_date", nullable = false)
    var endDate: LocalDateTime = LocalDateTime.now()

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()

    // История статусов - связь один-ко-многим
    // CascadeType.ALL при удалении подписки удаляется и история
    // orphanRemoval удаляет записи истории, если убрать их из коллекции
    @OneToMany(mappedBy = "subscription", cascade = [CascadeType.ALL], orphanRemoval = true)
    @OrderBy("changedAt DESC")
    var statusHistory: MutableList<SubscriptionStatusHistory> = mutableListOf()

    // Уведомления
    @OneToMany(mappedBy = "subscription", cascade = [CascadeType.ALL], orphanRemoval = true)
    var notifications: MutableList<SubscriptionNotification> = mutableListOf()

    // Хук - обновляем updatedAt перед каждым сохранением
    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
}
