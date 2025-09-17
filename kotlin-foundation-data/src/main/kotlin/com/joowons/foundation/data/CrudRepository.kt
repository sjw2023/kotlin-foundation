package com.joowons.foundation.data

import com.joowons.foundation.architecture.AggregateRoot
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface CrudRepository<T : AggregateRoot<ID>, ID> : BaseRepository<T, ID> {

    fun create(entity: T): T

    fun update(id: ID, entity: T): T

    fun findByIdOrThrow(id: ID): T = getById(id)

    fun existsByIdAndNotDeleted(id: ID): Boolean

    fun softDelete(id: ID): Boolean

    fun findAllActive(pageable: Pageable): Page<T>

    fun findAllActive(): List<T>
}