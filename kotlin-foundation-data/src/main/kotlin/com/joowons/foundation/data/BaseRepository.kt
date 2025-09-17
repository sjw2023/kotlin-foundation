package com.joowons.foundation.data

import com.joowons.foundation.architecture.AggregateRoot
import com.joowons.foundation.architecture.Repository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface BaseRepository<T : AggregateRoot<ID>, ID> : Repository<T, ID> {
    fun findAll(): List<T>
    fun findAll(pageable: Pageable): Page<T>
    fun count(): Long
    fun saveAll(aggregates: Iterable<T>): List<T>
    fun deleteAll()
    fun deleteAllById(ids: Iterable<ID>)
}