package com.joowons.foundation.service

import com.joowons.foundation.architecture.AggregateRoot
import com.joowons.foundation.architecture.EntityNotFoundException
import com.joowons.foundation.data.BaseRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

abstract class CrudService<T : AggregateRoot<ID>, ID>(
    protected val repository: BaseRepository<T, ID>
) {

    open fun findById(id: ID): T? = repository.findById(id)

    open fun getById(id: ID): T = repository.getById(id)

    open fun findAll(): List<T> = repository.findAll()

    open fun findAll(pageable: Pageable): Page<T> = repository.findAll(pageable)

    open fun save(entity: T): T = repository.save(entity)

    open fun create(entity: T): T {
        validateForCreate(entity)
        return repository.save(entity)
    }

    open fun update(id: ID, entity: T): T {
        if (!repository.existsById(id)) {
            throw EntityNotFoundException("Entity with id $id not found")
        }
        validateForUpdate(entity)
        return repository.save(entity)
    }

    open fun delete(entity: T) = repository.delete(entity)

    open fun deleteById(id: ID) {
        if (!repository.existsById(id)) {
            throw EntityNotFoundException("Entity with id $id not found")
        }
        repository.deleteById(id)
    }

    open fun existsById(id: ID): Boolean = repository.existsById(id)

    open fun count(): Long = repository.count()

    protected open fun validateForCreate(entity: T) {
        // Override in subclasses for specific validation
    }

    protected open fun validateForUpdate(entity: T) {
        // Override in subclasses for specific validation
    }
}