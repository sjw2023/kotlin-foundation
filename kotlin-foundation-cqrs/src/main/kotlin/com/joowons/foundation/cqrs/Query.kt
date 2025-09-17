package com.joowons.foundation.cqrs

import java.time.LocalDateTime
import java.util.*

interface Query<out Response> {
    val queryId: String
    val timestamp: LocalDateTime
}

abstract class BaseQuery<Response>(
    override val queryId: String = UUID.randomUUID().toString(),
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : Query<Response>