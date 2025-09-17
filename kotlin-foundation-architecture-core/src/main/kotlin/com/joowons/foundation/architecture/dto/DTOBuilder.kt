package com.joowons.foundation.architecture.dto

interface DTOBuilder<T : DataTransferObject> {
    fun build(): T
}

abstract class BaseDTOBuilder<T : DataTransferObject> : DTOBuilder<T> {
    protected var timestamp: java.time.LocalDateTime = java.time.LocalDateTime.now()

    fun withTimestamp(timestamp: java.time.LocalDateTime): BaseDTOBuilder<T> {
        this.timestamp = timestamp
        return this
    }
}

interface FluentMapper<Source, Target> {
    fun from(source: Source): Target
}

abstract class BaseFluentMapper<Source, Target> : FluentMapper<Source, Target> {

    protected fun <T> T?.ifNotNull(block: (T) -> Unit) {
        if (this != null) {
            block(this)
        }
    }

    protected fun <T> Collection<T>?.ifNotEmpty(block: (Collection<T>) -> Unit) {
        if (!this.isNullOrEmpty()) {
            block(this)
        }
    }

    protected fun String?.ifNotBlank(block: (String) -> Unit) {
        if (!this.isNullOrBlank()) {
            block(this)
        }
    }
}