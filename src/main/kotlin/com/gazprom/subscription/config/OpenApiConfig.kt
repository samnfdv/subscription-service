package com.gazprom.subscription.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Конфигурация Swagger / OpenAPI.
 *
 * После запуска сервиса документация доступна на:
 *   http://localhost:8080/swagger-ui.html  - красивый UI
 *   http://localhost:8080/api-docs          - сырой JSON
 *
 * Через Swagger UI можно тыкать все эндпоинты прямо в браузере.
 */
@Configuration
class OpenApiConfig {

    @Bean
    fun openAPI(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("Сервис учёта подписок")
                    .description("API для управления пользовательскими подписками")
                    .version("1.0.0")
            )
    }
}
