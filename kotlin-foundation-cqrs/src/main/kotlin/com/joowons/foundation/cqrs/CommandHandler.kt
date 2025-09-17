package com.joowons.foundation.cqrs

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class CommandHandler

interface CommandHandlerMarker<in C : Command, out R> {
    fun handle(command: C): R
}