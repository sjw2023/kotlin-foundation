package com.joowons.foundation.cqrs

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class QueryHandler

interface QueryHandlerMarker<in Q : Query<R>, out R> {
    fun handle(query: Q): R
}