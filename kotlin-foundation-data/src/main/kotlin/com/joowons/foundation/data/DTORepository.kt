package com.joowons.foundation.data

import com.joowons.foundation.architecture.AggregateRoot
import com.joowons.foundation.architecture.dto.ResponseDTO
import com.joowons.foundation.architecture.dto.ResponseMapper
import com.joowons.foundation.data.dto.ProjectionDTO
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface DTORepository<Entity : AggregateRoot<ID>, ID, DTO : ResponseDTO> {
    fun findByIdAsDTO(id: ID): DTO?
    fun findAllAsDTO(): List<DTO>
    fun findAllAsDTO(pageable: Pageable): Page<DTO>
    fun existsByIdAsDTO(id: ID): Boolean
    fun countAsDTO(): Long
}

abstract class BaseDTORepository<Entity : AggregateRoot<ID>, ID, DTO : ResponseDTO>(
    protected val repository: BaseRepository<Entity, ID>,
    protected val mapper: ResponseMapper<Entity, DTO>
) : DTORepository<Entity, ID, DTO> {

    override fun findByIdAsDTO(id: ID): DTO? {
        return repository.findById(id)?.let { mapper.toDTO(it) }
    }

    override fun findAllAsDTO(): List<DTO> {
        return repository.findAll().let { mapper.toDTOs(it) }
    }

    override fun findAllAsDTO(pageable: Pageable): Page<DTO> {
        return repository.findAll(pageable).map { mapper.toDTO(it) }
    }

    override fun existsByIdAsDTO(id: ID): Boolean {
        return repository.existsById(id)
    }

    override fun countAsDTO(): Long {
        return repository.count()
    }
}

interface ProjectionRepository<T : ProjectionDTO> {
    fun findProjections(type: String): List<T>
    fun findProjections(type: String, pageable: Pageable): Page<T>
    fun findProjectionById(id: String, type: String): T?
}

interface QueryOnlyRepository<Entity : AggregateRoot<ID>, ID> {
    fun findForQuery(id: ID): Entity?
    fun findAllForQuery(): List<Entity>
    fun findAllForQuery(pageable: Pageable): Page<Entity>
    fun existsForQuery(id: ID): Boolean
    fun countForQuery(): Long
}