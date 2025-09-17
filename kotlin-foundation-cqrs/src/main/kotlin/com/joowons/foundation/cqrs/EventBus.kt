package com.joowons.foundation.cqrs

import com.joowons.foundation.architecture.DomainEvent

interface EventBus {
    fun publish(event: DomainEvent)
    fun publish(events: List<DomainEvent>)
}

interface EventHandler<in T : DomainEvent> {
    fun handle(event: T)
}

class SimpleEventBus(
    private val handlers: Map<Class<out DomainEvent>, List<EventHandler<DomainEvent>>>
) : EventBus {

    override fun publish(event: DomainEvent) {
        val eventHandlers = handlers[event::class.java] ?: emptyList()
        eventHandlers.forEach { handler ->
            try {
                handler.handle(event)
            } catch (e: Exception) {
                // Log error but don't fail the entire operation
                println("Error handling event ${event::class.simpleName}: ${e.message}")
            }
        }
    }

    override fun publish(events: List<DomainEvent>) {
        events.forEach { publish(it) }
    }
}