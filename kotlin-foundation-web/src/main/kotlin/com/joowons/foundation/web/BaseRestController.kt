package com.joowons.foundation.web

import com.joowons.foundation.cqrs.Command
import com.joowons.foundation.cqrs.CommandBus
import com.joowons.foundation.cqrs.Query
import com.joowons.foundation.cqrs.QueryBus
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

abstract class BaseRestController {

    @Autowired
    protected lateinit var commandBus: CommandBus

    @Autowired
    protected lateinit var queryBus: QueryBus

    protected fun <T> executeCommand(
        command: () -> T,
        successMessage: String? = null
    ): ResponseEntity<StandardApiResponse<T>> {
        return try {
            val result = command()
            ResponseEntity.ok(StandardApiResponse.success(result, successMessage))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(StandardApiResponse.error(e.message ?: "Unknown error"))
        }
    }

    protected fun <T> executeQuery(
        query: () -> T
    ): ResponseEntity<StandardApiResponse<T>> {
        return try {
            val result = query()
            ResponseEntity.ok(StandardApiResponse.success(result))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(StandardApiResponse.error(e.message ?: "Unknown error"))
        }
    }

    protected fun <T> executePagedQuery(
        query: () -> Page<T>
    ): ResponseEntity<StandardApiResponse<PagedResponse<T>>> {
        return try {
            val page = query()
            val pagedResponse = PagedResponse.from(page)
            ResponseEntity.ok(StandardApiResponse.success(pagedResponse))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(StandardApiResponse.error(e.message ?: "Unknown error"))
        }
    }

    protected fun <R> send(command: Command): R = commandBus.send(command)

    protected fun <R> send(query: Query<R>): R = queryBus.send(query)

    protected fun success(): ResponseEntity<StandardApiResponse<Unit>> =
        ResponseEntity.ok(StandardApiResponse.success("Operation completed successfully"))

    protected fun <T> success(data: T, message: String? = null): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.ok(StandardApiResponse.success(data, message))

    protected fun <T> created(data: T, message: String? = null): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(StandardApiResponse.success(data, message))

    protected fun <T> badRequest(message: String): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.badRequest()
            .body(StandardApiResponse.error(message))

    protected fun <T> notFound(message: String = "Resource not found"): ResponseEntity<StandardApiResponse<T>> =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(StandardApiResponse.error(message))
}