package com.joowons.foundation.web.controller

import com.joowons.foundation.architecture.dto.*
import com.joowons.foundation.web.StandardApiResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ApiController(val value: String = "")

abstract class AbstractController {

    protected fun <T> ok(data: T): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.ok(StandardApiResponse.success(data))

    protected fun <T> ok(data: T, message: String): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.ok(StandardApiResponse.success(data, message))

    protected fun ok(message: String): ResponseEntity<StandardApiResponse<Unit>> =
        ResponseEntity.ok(StandardApiResponse.success(message))

    protected fun <T> created(data: T): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(StandardApiResponse.success(data, "Resource created successfully"))

    protected fun <T> created(data: T, message: String): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(StandardApiResponse.success(data, message))

    protected fun <T> accepted(data: T): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.ACCEPTED)
            .body(StandardApiResponse.success(data, "Request accepted"))

    protected fun <T> noContent(): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.NO_CONTENT).build()

    protected fun <T> badRequest(message: String): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.badRequest()
            .body(StandardApiResponse.error(message))

    protected fun <T> badRequest(errors: List<String>): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.badRequest()
            .body(StandardApiResponse.error(errors))

    protected fun <T> notFound(message: String = "Resource not found"): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(StandardApiResponse.error(message))

    protected fun <T> conflict(message: String): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.CONFLICT)
            .body(StandardApiResponse.error(message))

    protected fun <T> unprocessableEntity(message: String): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body(StandardApiResponse.error(message))

    protected fun <T> internalServerError(message: String = "Internal server error"): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(StandardApiResponse.error(message))
}