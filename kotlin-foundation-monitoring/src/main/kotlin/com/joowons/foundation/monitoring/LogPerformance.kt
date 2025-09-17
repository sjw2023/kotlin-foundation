package com.joowons.foundation.monitoring

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class LogPerformance(
    val threshold: Long = 1000, // milliseconds
    val level: LogLevel = LogLevel.WARN,
    val includeArgs: Boolean = false
)