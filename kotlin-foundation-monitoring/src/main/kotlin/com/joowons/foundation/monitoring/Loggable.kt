package com.joowons.foundation.monitoring

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Loggable(
    val level: LogLevel = LogLevel.INFO,
    val includeArgs: Boolean = true,
    val includeResult: Boolean = true,
    val includeExecutionTime: Boolean = false
)

enum class LogLevel {
    TRACE, DEBUG, INFO, WARN, ERROR
}