package com.joowons.foundation.web

import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

interface CrudController<T, ID> {

    @GetMapping("/{id}")
    fun findById(@PathVariable id: ID): ResponseEntity<StandardApiResponse<T>>

    @GetMapping
    fun findAll(pageable: Pageable): ResponseEntity<StandardApiResponse<PagedResponse<T>>>

    @PostMapping
    fun create(@RequestBody entity: T): ResponseEntity<StandardApiResponse<T>>

    @PutMapping("/{id}")
    fun update(@PathVariable id: ID, @RequestBody entity: T): ResponseEntity<StandardApiResponse<T>>

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: ID): ResponseEntity<StandardApiResponse<Unit>>
}