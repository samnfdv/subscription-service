package com.gazprom.subscription

import com.fasterxml.jackson.databind.ObjectMapper
import com.gazprom.subscription.dto.CreateSubscriptionRequest
import com.gazprom.subscription.dto.UpdateStatusRequest
import com.gazprom.subscription.entity.SubscriptionStatus
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Интеграционный тест - поднимает ВЕСЬ Spring Boot контекст.
 * Использует H2 (in-memory БД) - не нужен реальный PostgreSQL.
 *
 * MockMvc - позволяет делать HTTP запросы к контроллерам без реального сервера.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class SubscriptionIntegrationTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    private val baseUrl = "/api/v1/subscriptions"

    private fun createRequest(
        userId: String = "user-test",
        endDate: LocalDateTime = LocalDateTime.now().plusMonths(1)
    ) = CreateSubscriptionRequest(
        userId = userId,
        serviceName = "TestService",
        plan = "BASIC",
        price = BigDecimal("100.00"),
        startDate = LocalDateTime.now(),
        endDate = endDate
    )

    @Test
    fun `POST subscriptions - should create and return 201`() {
        mockMvc.perform(
            post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest()))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.userId").value("user-test"))
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.id").isNumber)
    }

    @Test
    fun `GET subscriptions by id - should return subscription`() {
        // Сначала создаём подписку
        val response = mockMvc.perform(
            post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest()))
        )
            .andExpect(status().isCreated)
            .andReturn()

        // Вытаскиваем ID из ответа
        val json = objectMapper.readTree(response.response.contentAsString)
        val id = json.get("id").asLong()

        // Теперь получаем по ID
        mockMvc.perform(get("$baseUrl/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.statusHistory").isArray)
    }

    @Test
    fun `GET subscriptions - should return page with content`() {
        // Создаём подписку
        mockMvc.perform(
            post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest(userId = "user-for-list")))
        ).andExpect(status().isCreated)

        // Получаем список с фильтром
        mockMvc.perform(
            get(baseUrl)
                .param("userId", "user-for-list")
                .param("size", "10")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content").isArray)
            .andExpect(jsonPath("$.totalElements").isNumber)
    }

    @Test
    fun `PATCH status - should change status`() {
        // Создаём
        val createResponse = mockMvc.perform(
            post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest()))
        ).andReturn()

        val id = objectMapper.readTree(createResponse.response.contentAsString).get("id").asLong()

        // Меняем статус на PAUSED
        val updateRequest = UpdateStatusRequest(SubscriptionStatus.PAUSED, "Тест")
        mockMvc.perform(
            patch("$baseUrl/$id/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("PAUSED"))
    }

    @Test
    fun `DELETE - should cancel subscription`() {
        val createResponse = mockMvc.perform(
            post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest()))
        ).andReturn()

        val id = objectMapper.readTree(createResponse.response.contentAsString).get("id").asLong()

        mockMvc.perform(delete("$baseUrl/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("CANCELLED"))
    }

    @Test
    fun `GET active - should return active subscriptions for user`() {
        val userId = "active-user-test"
        mockMvc.perform(
            post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest(userId = userId)))
        ).andExpect(status().isCreated)

        mockMvc.perform(
            get("$baseUrl/active")
                .param("userId", userId)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content").isArray)
    }

    @Test
    fun `GET stats - should return statistics`() {
        mockMvc.perform(get("$baseUrl/stats"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.totalCount").isNumber)
            .andExpect(jsonPath("$.byStatus").isMap)
    }

    @Test
    fun `POST - invalid request should return 400`() {
        val invalidRequest = mapOf("userId" to "")  // пустой userId

        mockMvc.perform(
            post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest))
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `GET not found - should return 404`() {
        mockMvc.perform(get("$baseUrl/99999"))
            .andExpect(status().isNotFound)
    }
}
