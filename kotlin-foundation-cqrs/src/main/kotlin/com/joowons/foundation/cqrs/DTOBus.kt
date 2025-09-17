package com.joowons.foundation.cqrs

import com.joowons.foundation.architecture.dto.CommandDTO
import com.joowons.foundation.architecture.dto.QueryDTO

interface DTOCommandBus {
    fun <R> send(commandDto: CommandDTO): R
}

interface DTOQueryBus {
    fun <R> send(queryDto: QueryDTO): R
}

class DTOCommandBusImpl(
    private val commandBus: CommandBus,
    private val dtoCommandHandlers: Map<Class<out CommandDTO>, DTOCommandHandler<CommandDTO, Any>>
) : DTOCommandBus {

    @Suppress("UNCHECKED_CAST")
    override fun <R> send(commandDto: CommandDTO): R {
        val handler = dtoCommandHandlers[commandDto::class.java]
            ?: throw CommandHandlerNotFoundException("No DTO handler found for command: ${commandDto::class.java.simpleName}")

        return handler.execute(commandDto) as R
    }
}

class DTOQueryBusImpl(
    private val queryBus: QueryBus,
    private val dtoQueryHandlers: Map<Class<out QueryDTO>, DTOQueryHandler<QueryDTO, Any>>
) : DTOQueryBus {

    @Suppress("UNCHECKED_CAST")
    override fun <R> send(queryDto: QueryDTO): R {
        val handler = dtoQueryHandlers[queryDto::class.java]
            ?: throw QueryHandlerNotFoundException("No DTO handler found for query: ${queryDto::class.java.simpleName}")

        return handler.execute(queryDto) as R
    }
}

interface DTOCommandHandler<DTO : CommandDTO, Response> {
    fun execute(dto: DTO): Response
}

interface DTOQueryHandler<DTO : QueryDTO, Response> {
    fun execute(dto: DTO): Response
}

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class DTOCommandHandlerAnnotation

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class DTOQueryHandlerAnnotation