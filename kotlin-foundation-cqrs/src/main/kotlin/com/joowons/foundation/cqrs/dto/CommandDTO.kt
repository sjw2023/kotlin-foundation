package com.joowons.foundation.cqrs.dto

import com.joowons.foundation.architecture.dto.*
import com.joowons.foundation.cqrs.Command
import com.joowons.foundation.cqrs.Query
import java.time.LocalDateTime
import java.util.*

abstract class DTOCommand(
    override val commandId: String = UUID.randomUUID().toString(),
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : BaseCommandDTO(), Command

abstract class DTOQuery<Response>(
    override val queryId: String = UUID.randomUUID().toString(),
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : BaseQueryDTO(), Query<Response>

interface CommandMapper<DTO : CommandDTO, CMD : Command> {
    fun toCommand(dto: DTO): CMD
}

interface QueryMapper<DTO : QueryDTO, QRY : Query<*>> {
    fun toQuery(dto: DTO): QRY
}

abstract class BaseDTOCommandHandler<DTO : CommandDTO, CMD : Command, Response>(
    private val commandMapper: CommandMapper<DTO, CMD>
) {
    abstract fun handleCommand(command: CMD): Response

    fun execute(dto: DTO): Response {
        val command = commandMapper.toCommand(dto)
        return handleCommand(command)
    }
}

abstract class BaseDTOQueryHandler<DTO : QueryDTO, QRY : Query<Response>, Response>(
    private val queryMapper: QueryMapper<DTO, QRY>
) {
    abstract fun handleQuery(query: QRY): Response

    fun execute(dto: DTO): Response {
        val query = queryMapper.toQuery(dto)
        return handleQuery(query)
    }
}