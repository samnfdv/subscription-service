# Сервис учёта пользовательских подписок

Spring Boot сервис для управления подписками пользователей на различные сервисы.

## Быстрый старт

### Вариант 1: H2 (без установки PostgreSQL)

```bash
./gradlew bootRun
```

Сервис поднимется на http://localhost:8080

- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:subscriptiondb`)

### Вариант 2: Docker Compose (PostgreSQL)

```bash
docker-compose up -d
```

## Запуск тестов

```bash
./gradlew test
```

## API Эндпоинты

| Метод  | URL                                    | Описание                            |
|--------|----------------------------------------|-------------------------------------|
| POST   | /api/v1/subscriptions                  | Создать подписку                    |
| GET    | /api/v1/subscriptions/{id}             | Получить подписку по ID             |
| GET    | /api/v1/subscriptions                  | Список с фильтрами и пагинацией     |
| PATCH  | /api/v1/subscriptions/{id}/status      | Изменить статус                     |
| DELETE | /api/v1/subscriptions/{id}             | Отменить подписку                   |
| POST   | /api/v1/subscriptions/{id}/pause       | Приостановить подписку              |
| POST   | /api/v1/subscriptions/{id}/resume      | Возобновить подписку                |
| GET    | /api/v1/subscriptions/active           | Активные подписки пользователя      |
| GET    | /api/v1/subscriptions/stats            | Статистика                          |
| GET    | /api/v1/subscriptions/export/csv       | Экспорт в CSV                       |

## Фильтры (GET /api/v1/subscriptions)

```
?userId=user-123
?serviceName=Газпром+TV
?status=ACTIVE
?createdFrom=2024-01-01T00:00:00
?createdTo=2024-12-31T23:59:59
?page=0&size=20&sort=createdAt,desc
```

## Жизненный цикл статусов

```
ACTIVE ──► PAUSED ──► ACTIVE
  │           │
  ▼           ▼
CANCELLED  CANCELLED

(любой) ──► EXPIRED  [автоматически по scheduler]
```

## Стек

- Kotlin + Spring Boot 3.2
- PostgreSQL / H2
- Spring Data JPA + Specifications
- Liquibase (миграции)
- Swagger / OpenAPI 3
- JUnit 5
- Actuator + Micrometer (метрики на /actuator/prometheus)
- Scheduler для автоперевода в EXPIRED
- Экспорт в CSV
- История изменения статусов
