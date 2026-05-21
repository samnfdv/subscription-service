package com.gazprom.subscription

import com.gazprom.subscription.dto.CreateSubscriptionRequest
import com.gazprom.subscription.dto.UpdateStatusRequest
import com.gazprom.subscription.entity.Subscription
import com.gazprom.subscription.entity.SubscriptionStatus
import com.gazprom.subscription.mapper.SubscriptionMapper
import com.gazprom.subscription.repository.SubscriptionRepository
import com.gazprom.subscription.service.SubscriptionService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import org.springframework.boot.test.context.SpringBootTest
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

/**
 * Unit-тесты для SubscriptionService.

 * Здесь мы НЕ поднимаем Spring контекст и НЕ ходим в БД.
 * Вместо реального репозитория используем mock (заглушку).
 */
class SubscriptionServiceTest {

    // mock() создаёт "заглушку" —-объект который ничего не делает по умолчанию
    private val repository: SubscriptionRepository = mock()
    private val mapper = SubscriptionMapper()
    private val service = SubscriptionService(repository, mapper)

    // Вспомогательный метод - создаём тестовую подписку
    private fun createTestSubscription(
        id: Long = 1L,
        status: SubscriptionStatus = SubscriptionStatus.ACTIVE,
        endDate: LocalDateTime = LocalDateTime.now().plusMonths(1)
    ): Subscription {
        return Subscription().apply {
            // Используем reflection для установки id (он val в entity)
            val idField = Subscription::class.java.getDeclaredField("id")
            idField.isAccessible = true
            idField.set(this, id)

            this.userId = "user-test"
            this.serviceName = "TestService"
            this.plan = "BASIC"
            this.price = BigDecimal("100.00")
            this.status = status
            this.startDate = LocalDateTime.now().minusDays(1)
            this.endDate = endDate
            this.createdAt = LocalDateTime.now().minusDays(1)
            this.updatedAt = LocalDateTime.now().minusDays(1)
        }
    }

    @Test
    fun `create subscription - happy path`() {
        // GIVEN - подготовка данных
        val request = CreateSubscriptionRequest(
            userId = "user-1",
            serviceName = "Газпром TV",
            plan = "PREMIUM",
            price = BigDecimal("299.99"),
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusMonths(1)
        )

        val savedSub = createTestSubscription()
        // whenever - когда вызывается repository.save(...) с любым аргументом - вернуть savedSub
        whenever(repository.save(any<Subscription>())).thenAnswer { it.arguments[0] as Subscription }

        // WHEN - выполняем действие
        val result = service.create(request)

        // THEN - проверяем результат
        assertNotNull(result)
        verify(repository).save(any())  // убеждаемся что save был вызван
    }

    @Test
    fun `create subscription - end date before start date should throw`() {
        val request = CreateSubscriptionRequest(
            userId = "user-1",
            serviceName = "Test",
            plan = "BASIC",
            price = BigDecimal("100"),
            startDate = LocalDateTime.now().plusDays(5),
            endDate = LocalDateTime.now()  // endDate раньше startDate!
        )

        // assertThrows - ожидаем что метод бросит исключение
        assertThrows<IllegalArgumentException> {
            service.create(request)
        }
    }

    @Test
    fun `getById - not found should throw NoSuchElementException`() {
        whenever(repository.findById(999L)).thenReturn(Optional.empty())

        assertThrows<NoSuchElementException> {
            service.getById(999L)
        }
    }

    @Test
    fun `cancel active subscription - should succeed`() {
        val subscription = createTestSubscription(status = SubscriptionStatus.ACTIVE)
        whenever(repository.findById(1L)).thenReturn(Optional.of(subscription))
        whenever(repository.save(any<Subscription>())).thenAnswer { it.arguments[0] as Subscription }

        val result = service.cancel(1L, "Тест отмены")

        verify(repository).save(any())
        // Статус должен стать CANCELLED
        assertEquals(SubscriptionStatus.CANCELLED, subscription.status)
    }

    @Test
    fun `cancel already cancelled subscription - should throw`() {
        val subscription = createTestSubscription(status = SubscriptionStatus.CANCELLED)
        whenever(repository.findById(1L)).thenReturn(Optional.of(subscription))

        // CANCELLED -> CANCELLED запрещено через canTransitionTo
        assertThrows<IllegalStateException> {
            service.cancel(1L)
        }
    }

    @Test
    fun `pause active subscription - should succeed`() {
        val subscription = createTestSubscription(status = SubscriptionStatus.ACTIVE)
        whenever(repository.findById(1L)).thenReturn(Optional.of(subscription))
        whenever(repository.save(any<Subscription>())).thenAnswer { it.arguments[0] as Subscription }

        service.pause(1L)

        assertEquals(SubscriptionStatus.PAUSED, subscription.status)
    }

    @Test
    fun `resume paused subscription - should succeed`() {
        val subscription = createTestSubscription(
            status = SubscriptionStatus.PAUSED,
            endDate = LocalDateTime.now().plusMonths(1)  // ещё не истекла
        )
        whenever(repository.findById(1L)).thenReturn(Optional.of(subscription))
        whenever(repository.save(any<Subscription>())).thenAnswer { it.arguments[0] as Subscription }

        service.resume(1L)

        assertEquals(SubscriptionStatus.ACTIVE, subscription.status)
    }

    @Test
    fun `resume expired subscription - should throw`() {
        val subscription = createTestSubscription(
            status = SubscriptionStatus.PAUSED,
            endDate = LocalDateTime.now().minusDays(1)  // уже истекла
        )
        whenever(repository.findById(1L)).thenReturn(Optional.of(subscription))

        assertThrows<IllegalStateException> {
            service.resume(1L)
        }
    }

    @Test
    fun `expire subscriptions - should update status to EXPIRED`() {
        val sub1 = createTestSubscription(1L, SubscriptionStatus.ACTIVE, LocalDateTime.now().minusDays(1))
        val sub2 = createTestSubscription(2L, SubscriptionStatus.PAUSED, LocalDateTime.now().minusDays(2))

        whenever(repository.findExpiredSubscriptions(any(), any())).thenReturn(listOf(sub1, sub2))
        whenever(repository.saveAll(any<List<Subscription>>())).thenReturn(listOf(sub1, sub2))

        val count = service.expireSubscriptions()

        assertEquals(2, count)
        assertEquals(SubscriptionStatus.EXPIRED, sub1.status)
        assertEquals(SubscriptionStatus.EXPIRED, sub2.status)
    }

    @Test
    fun `status history - should have entry after status change`() {
        val subscription = createTestSubscription(status = SubscriptionStatus.ACTIVE)
        whenever(repository.findById(1L)).thenReturn(Optional.of(subscription))
        whenever(repository.save(any<Subscription>())).thenAnswer { it.arguments[0] as Subscription }

        service.pause(1L, "Тест истории")

        // Проверяем что запись добавилась в историю
        assertTrue(subscription.statusHistory.isNotEmpty())
        assertEquals(SubscriptionStatus.PAUSED, subscription.statusHistory.last().newStatus)
        assertEquals("Тест истории", subscription.statusHistory.last().reason)
    }
}
