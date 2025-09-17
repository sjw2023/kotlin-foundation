package com.joowons.foundation.cqrs

import java.time.LocalDateTime
import java.util.*

interface Command {
    val commandId: String
    val timestamp: LocalDateTime
}

abstract class BaseCommand(
    override val commandId: String = UUID.randomUUID().toString(),
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : Command