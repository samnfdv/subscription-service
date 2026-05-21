package com.gazprom.subscription.config

import com.gazprom.subscription.dto.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/**
 * Глобальный обработчик исключений для всех контроллеров.
 * Перехватывает исключения и возвращает понятный JSON вместо stacktrace.
 */
@RestControllerAdvice
class GlobalExceptionHandler {

    // Подписка не найдена 404
    @ExceptionHandler(NoSuchElementException::class)
    fun handleNotFound(ex: NoSuchElementException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            ErrorResponse(error = "NOT_FOUND", message = ex.message ?: "Ресурс не найден")
        )
    }

    // Невалидный переход статуса или бизнес-ошибка 409 Conflict
    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalState(ex: IllegalStateException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            ErrorResponse(error = "INVALID_STATE_TRANSITION", message = ex.message ?: "Недопустимая операция")
        )
    }

    // Невалидные данные (require{}) 400
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(error = "INVALID_ARGUMENT", message = ex.message ?: "Неверные данные")
        )
    }

    // Ошибки валидации @Valid 400 с деталями по каждому полю
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val details = ex.bindingResult.allErrors
            .joinToString("; ") { error ->
                val field = (error as? FieldError)?.field ?: error.objectName
                "$field: ${error.defaultMessage}"
            }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(error = "VALIDATION_ERROR", message = details)
        )
    }
}
