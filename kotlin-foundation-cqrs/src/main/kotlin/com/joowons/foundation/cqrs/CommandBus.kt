package com.joowons.foundation.cqrs

interface CommandBus {
    fun <R> send(command: Command): R
}

class CommandHandlerNotFoundException(commandType: String) :
    RuntimeException("No handler found for command type: $commandType")

class SimpleCommandBus(
    private val handlers: Map<Class<out Command>, CommandHandlerMarker<Command, Any>>
) : CommandBus {

    @Suppress("UNCHECKED_CAST")
    override fun <R> send(command: Command): R {
        val handler = handlers[command::class.java]
            ?: throw CommandHandlerNotFoundException(command::class.java.simpleName)

        return handler.handle(command) as R
    }
}