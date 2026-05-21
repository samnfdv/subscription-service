# Многоэтапная сборка — сначала собираем, потом запускаем
# Это уменьшает размер финального образа

# Этап 1: сборка
FROM gradle:8.7-jdk17 AS builder
WORKDIR /app
COPY . .
RUN gradle bootJar --no-daemon

# Этап 2: запуск (только JRE, без Gradle)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
