package com.joowons.foundation.web.controller

import com.joowons.foundation.architecture.dto.QueryDTO
import com.joowons.foundation.architecture.dto.QueryValidation
import com.joowons.foundation.cqrs.Query
import com.joowons.foundation.cqrs.QueryBus
import com.joowons.foundation.web.PagedResponse
import com.joowons.foundation.web.StandardApiResponse
import org.springframework.data.domain.Page
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody

abstract class QueryController(
    protected val queryBus: QueryBus
) : AbstractController() {

    protected inline fun <reified T : Query<R>, R> executeQuery(
        queryDto: QueryDTO,
        crossinline mapper: (QueryDTO) -> T
    ): ResponseEntity<StandardApiResponse<R>> {
        return try {
            val query = mapper(queryDto)
            val result = queryBus.send(query)
            ok(result)
        } catch (e: Exception) {
            handleQueryError(e)
        }
    }

    protected inline fun <reified T : Query<Page<R>>, R> executePagedQuery(
        queryDto: QueryDTO,
        crossinline mapper: (QueryDTO) -> T
    ): ResponseEntity<StandardApiResponse<PagedResponse<R>>> {
        return try {
            val query = mapper(queryDto)
            val page = queryBus.send(query)
            val pagedResponse = PagedResponse.from(page)
            ok(pagedResponse)
        } catch (e: Exception) {
            handleQueryError(e)
        }
    }

    @PostMapping("/search")
    protected fun <T : Query<R>, R> searchByQuery(
        @RequestBody @Validated(QueryValidation::class) queryDto: QueryDTO,
        mapper: (QueryDTO) -> T
    ): ResponseEntity<StandardApiResponse<R>> {
        return try {
            val query = mapper(queryDto)
            val result = queryBus.send(query)
            ok(result)
        } catch (e: Exception) {
            handleQueryError(e)
        }
    }

    protected fun <R> handleQueryError(exception: Exception): ResponseEntity<StandardApiResponse<R>> {
        return when (exception) {
            is IllegalArgumentException -> badRequest(exception.message ?: "Invalid query")
            is NoSuchElementException -> notFound("Resource not found")
            else -> internalServerError("Query execution failed: ${exception.message}")
        }
    }
}

abstract class ReadOnlyQueryController(
    queryBus: QueryBus
) : QueryController(queryBus) {

    // Only GET operations are allowed in read-only controllers

    @GetMapping("/search")
    protected fun searchByGetQuery(
        queryDto: QueryDTO,
        mapper: (QueryDTO) -> Query<Any>
    ): ResponseEntity<StandardApiResponse<Any>> {
        return try {
            val query = mapper(queryDto)
            val result = queryBus.send(query)
            ok(result)
        } catch (e: Exception) {
            handleQueryError(e)
        }
    }
}