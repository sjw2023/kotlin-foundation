package com.joowons.foundation.architecture

import java.time.LocalDateTime

abstract class Entity<ID>(
    open val id: ID
) {
    var createdAt: LocalDateTime = LocalDateTime.now()
        protected set

    var updatedAt: LocalDateTime = LocalDateTime.now()
        protected set

    protected fun markAsUpdated() {
        updatedAt = LocalDateTime.now()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Entity<*>) return false
        return id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: 0

    override fun toString(): String = "${this::class.simpleName}(id=$id)"
}