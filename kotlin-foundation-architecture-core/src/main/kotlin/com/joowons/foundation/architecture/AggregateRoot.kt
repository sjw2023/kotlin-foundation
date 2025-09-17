package com.joowons.foundation.architecture

abstract class AggregateRoot<ID>(
    id: ID
) : Entity<ID>(id) {

    private val _domainEvents = mutableListOf<DomainEvent>()

    val domainEvents: List<DomainEvent>
        get() = _domainEvents.toList()

    protected fun addDomainEvent(event: DomainEvent) {
        _domainEvents.add(event)
        markAsUpdated()
    }

    fun clearDomainEvents() {
        _domainEvents.clear()
    }

    fun hasDomainEvents(): Boolean = _domainEvents.isNotEmpty()
}