package com.joowons.foundation.service

import com.joowons.foundation.architecture.AggregateRoot
import com.joowons.foundation.architecture.dto.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

abstract class DTOService<
    Entity : AggregateRoot<ID>,
    ID,
    CreateRequest : RequestDTO,
    UpdateRequest : RequestDTO,
    Response : ResponseDTO
>(
    protected val crudService: CrudService<Entity, ID>,
    protected val createMapper: RequestMapper<Entity, CreateRequest>,
    protected val updateMapper: RequestMapper<Entity, UpdateRequest>,
    protected val responseMapper: ResponseMapper<Entity, Response>
) {

    open fun findById(id: ID): Response? {
        return crudService.findById(id)?.let { responseMapper.toDTO(it) }
    }

    open fun getById(id: ID): Response {
        val entity = crudService.getById(id)
        return responseMapper.toDTO(entity)
    }

    open fun findAll(): List<Response> {
        return crudService.findAll().let { responseMapper.toDTOs(it) }
    }

    open fun findAll(pageable: Pageable): Page<Response> {
        return crudService.findAll(pageable).map { responseMapper.toDTO(it) }
    }

    open fun create(request: CreateRequest): Response {
        validateForCreate(request)
        val entity = createMapper.toEntity(request)
        val savedEntity = crudService.create(entity)
        return responseMapper.toDTO(savedEntity)
    }

    open fun update(id: ID, request: UpdateRequest): Response {
        validateForUpdate(request)
        val entity = updateMapper.toEntity(request)
        val savedEntity = crudService.update(id, entity)
        return responseMapper.toDTO(savedEntity)
    }

    open fun delete(id: ID) {
        crudService.deleteById(id)
    }

    open fun existsById(id: ID): Boolean = crudService.existsById(id)

    open fun count(): Long = crudService.count()

    protected open fun validateForCreate(request: CreateRequest) {
        // Override in subclasses for specific validation
    }

    protected open fun validateForUpdate(request: UpdateRequest) {
        // Override in subclasses for specific validation
    }
}

interface DTOServiceMarker<CreateRequest : RequestDTO, UpdateRequest : RequestDTO, Response : ResponseDTO>