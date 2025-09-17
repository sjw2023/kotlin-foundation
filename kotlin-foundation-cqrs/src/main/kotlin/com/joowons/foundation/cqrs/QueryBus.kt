package com.joowons.foundation.cqrs

interface QueryBus {
    fun <R> send(query: Query<R>): R
}

class QueryHandlerNotFoundException(queryType: String) :
    RuntimeException("No handler found for query type: $queryType")

class SimpleQueryBus(
    private val handlers: Map<Class<out Query<*>>, QueryHandlerMarker<Query<Any>, Any>>
) : QueryBus {

    @Suppress("UNCHECKED_CAST")
    override fun <R> send(query: Query<R>): R {
        val handler = handlers[query::class.java]
            ?: throw QueryHandlerNotFoundException(query::class.java.simpleName)

        return handler.handle(query as Query<Any>) as R
    }
}