package com.joowons.foundation.data

import com.joowons.foundation.architecture.Specification
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface QueryRepository<T> {

    fun findAll(): List<T>

    fun findAll(pageable: Pageable): Page<T>

    fun findBy(specification: Specification<T>): List<T>

    fun findBy(specification: Specification<T>, pageable: Pageable): Page<T>

    fun countBy(specification: Specification<T>): Long

    fun existsBy(specification: Specification<T>): Boolean

    fun findOneBy(specification: Specification<T>): T?

    fun findFirst(pageable: Pageable): T?
}