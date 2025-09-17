package com.joowons.foundation.web

import com.joowons.foundation.architecture.EntityNotFoundException
import com.joowons.foundation.cqrs.CommandHandlerNotFoundException
import com.joowons.foundation.cqrs.QueryHandlerNotFoundException
import com.joowons.foundation.web.validation.DTOValidationException
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class EnhancedGlobalExceptionHandler : GlobalExceptionHandler() {

    @ExceptionHandler(DTOValidationException::class)
    fun handleDTOValidation(
        ex: DTOValidationException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        val errors = ex.errors.map { "${it.field}: ${it.message}" }
        return ResponseEntity.badRequest()
            .body(StandardApiResponse.error("DTO validation failed", errors, request.requestURI))
    }

    @ExceptionHandler(IllegalArgumentException::class)
    override fun handleIllegalArgument(
        ex: IllegalArgumentException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        return ResponseEntity.badRequest()
            .body(StandardApiResponse.error("Invalid request: ${ex.message}", path = request.requestURI))
    }

    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalState(
        ex: IllegalStateException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(StandardApiResponse.error("Operation not allowed: ${ex.message}", path = request.requestURI))
    }

    @ExceptionHandler(UnsupportedOperationException::class)
    fun handleUnsupportedOperation(
        ex: UnsupportedOperationException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
            .body(StandardApiResponse.error("Operation not supported: ${ex.message}", path = request.requestURI))
    }

    @ExceptionHandler(SecurityException::class)
    fun handleSecurity(
        ex: SecurityException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(StandardApiResponse.error("Access denied", path = request.requestURI))
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun handleNoSuchElement(
        ex: NoSuchElementException,
        request: HttpServletRequest
    ): ResponseEntity<StandardApiResponse<Unit>> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(StandardApiResponse.error("Resource not found: ${ex.message}", path = request.requestURI))
    }
}