package com.joowons.foundation.web.controller

import com.joowons.foundation.architecture.AggregateRoot
import com.joowons.foundation.architecture.dto.*
import com.joowons.foundation.service.CrudService
import com.joowons.foundation.web.PagedResponse
import com.joowons.foundation.web.StandardApiResponse
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

abstract class CrudRestController<
    Entity : AggregateRoot<ID>,
    ID,
    CreateRequest : RequestDTO,
    UpdateRequest : RequestDTO,
    Response : ResponseDTO
>(
    protected val service: CrudService<Entity, ID>,
    protected val createMapper: RequestMapper<Entity, CreateRequest>,
    protected val updateMapper: RequestMapper<Entity, UpdateRequest>,
    protected val responseMapper: ResponseMapper<Entity, Response>
) : AbstractController() {

    @GetMapping("/{id}")
    open fun findById(@PathVariable id: ID): ResponseEntity<StandardApiResponse<Response>> {
        val entity = service.getById(id)
        val response = responseMapper.toDTO(entity)
        return ok(response)
    }

    @GetMapping
    open fun findAll(pageable: Pageable): ResponseEntity<StandardApiResponse<PagedResponse<Response>>> {
        val page = service.findAll(pageable)
        val mappedPage = page.map { responseMapper.toDTO(it) }
        val pagedResponse = PagedResponse.from(mappedPage)
        return ok(pagedResponse)
    }

    @PostMapping
    open fun create(
        @RequestBody @Validated(CreateValidation::class) request: CreateRequest
    ): ResponseEntity<StandardApiResponse<Response>> {
        val entity = createMapper.toEntity(request)
        val savedEntity = service.create(entity)
        val response = responseMapper.toDTO(savedEntity)
        return created(response)
    }

    @PutMapping("/{id}")
    open fun update(
        @PathVariable id: ID,
        @RequestBody @Validated(UpdateValidation::class) request: UpdateRequest
    ): ResponseEntity<StandardApiResponse<Response>> {
        val entity = updateMapper.toEntity(request)
        val savedEntity = service.update(id, entity)
        val response = responseMapper.toDTO(savedEntity)
        return ok(response)
    }

    @DeleteMapping("/{id}")
    open fun delete(@PathVariable id: ID): ResponseEntity<StandardApiResponse<Unit>> {
        service.deleteById(id)
        return ok("Resource deleted successfully")
    }

    @GetMapping("/{id}/exists")
    open fun exists(@PathVariable id: ID): ResponseEntity<StandardApiResponse<Boolean>> {
        val exists = service.existsById(id)
        return ok(exists)
    }

    @GetMapping("/count")
    open fun count(): ResponseEntity<StandardApiResponse<Long>> {
        val count = service.count()
        return ok(count)
    }
}