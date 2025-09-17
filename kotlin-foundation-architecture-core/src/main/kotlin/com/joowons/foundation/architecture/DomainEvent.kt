package com.joowons.foundation.architecture

import java.time.LocalDateTime
import java.util.*

interface DomainEvent {
    val eventId: String
    val occurredAt: LocalDateTime
    val aggregateId: String
    val eventType: String
}

abstract class BaseDomainEvent(
    override val aggregateId: String,
    override val eventType: String = "",
    override val eventId: String = UUID.randomUUID().toString(),
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent {

    init {
        require(aggregateId.isNotBlank()) { "Aggregate ID cannot be blank" }
    }
}