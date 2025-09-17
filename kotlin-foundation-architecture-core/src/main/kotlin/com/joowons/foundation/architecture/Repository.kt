package com.joowons.foundation.architecture

interface Repository<T : AggregateRoot<ID>, ID> {
    fun save(aggregate: T): T
    fun findById(id: ID): T?
    fun getById(id: ID): T = findById(id) ?: throw EntityNotFoundException("Entity with id $id not found")
    fun delete(aggregate: T)
    fun deleteById(id: ID)
    fun existsById(id: ID): Boolean
}

class EntityNotFoundException(message: String) : RuntimeException(message)