package com.joowons.foundation.web

import com.joowons.foundation.architecture.EntityNotFoundException
import com.joowons.foundation.cqrs.CommandHandlerNotFoundException
import com.joowons.foundation.cqrs.QueryHandlerNotFoundException
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException::class)
    fun handleEntityNotFound(
        ex: EntityNotFoundException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(StandardApiResponse.error(ex.message ?: "Entity not found", path = request.requestURI))
    }

    @ExceptionHandler(CommandHandlerNotFoundException::class, QueryHandlerNotFoundException::class)
    fun handleHandlerNotFound(
        ex: RuntimeException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(StandardApiResponse.error(ex.message ?: "Handler not found", path = request.requestURI))
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationErrors(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        val errors = ex.bindingResult.allErrors.map { error ->
            when (error) {
                is FieldError -> "${error.field}: ${error.defaultMessage}"
                else -> error.defaultMessage ?: "Validation error"
            }
        }
        return ResponseEntity.badRequest()
            .body(StandardApiResponse.error("Validation failed", errors, request.requestURI))
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(
        ex: IllegalArgumentException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        return ResponseEntity.badRequest()
            .body(StandardApiResponse.error(ex.message ?: "Invalid argument", path = request.requestURI))
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(
        ex: Exception,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(StandardApiResponse.error("Internal server error", path = request.requestURI))
    }
}