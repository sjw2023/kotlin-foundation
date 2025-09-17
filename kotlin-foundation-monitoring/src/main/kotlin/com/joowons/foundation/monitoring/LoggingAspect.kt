package com.joowons.foundation.monitoring

import com.joowons.foundation.monitoring.context.RequestLoggingContext
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Aspect
@Component
class LoggingAspect {

    @Around("@annotation(loggable)")
    fun logExecution(joinPoint: ProceedingJoinPoint, loggable: Loggable): Any? {
        val logger = LoggerFactory.getLogger(joinPoint.target::class.java)
        val methodName = "${joinPoint.signature.declaringTypeName}.${joinPoint.signature.name}"

        val context = RequestLoggingContext.currentOrNull()
        val correlationInfo = context?.let { "[${it.correlationId}]" } ?: "[No-Correlation]"

        val startTime = System.currentTimeMillis()

        try {
            if (loggable.includeArgs) {
                val args = joinPoint.args.joinToString(", ") { it?.toString() ?: "null" }
                logMessage(logger, loggable.level, "$correlationInfo Executing: $methodName with args: [$args]")
            } else {
                logMessage(logger, loggable.level, "$correlationInfo Executing: $methodName")
            }

            val result = joinPoint.proceed()

            val executionTime = System.currentTimeMillis() - startTime

            if (loggable.includeResult && loggable.includeExecutionTime) {
                logMessage(logger, loggable.level, "$correlationInfo Completed: $methodName in ${executionTime}ms with result: $result")
            } else if (loggable.includeResult) {
                logMessage(logger, loggable.level, "$correlationInfo Completed: $methodName with result: $result")
            } else if (loggable.includeExecutionTime) {
                logMessage(logger, loggable.level, "$correlationInfo Completed: $methodName in ${executionTime}ms")
            } else {
                logMessage(logger, loggable.level, "$correlationInfo Completed: $methodName")
            }

            return result
        } catch (e: Exception) {
            val executionTime = System.currentTimeMillis() - startTime
            logMessage(logger, LogLevel.ERROR, "$correlationInfo Failed: $methodName in ${executionTime}ms with error: ${e.message}")
            throw e
        }
    }

    @Around("@annotation(logPerformance)")
    fun logPerformance(joinPoint: ProceedingJoinPoint, logPerformance: LogPerformance): Any? {
        val logger = LoggerFactory.getLogger(joinPoint.target::class.java)
        val methodName = "${joinPoint.signature.declaringTypeName}.${joinPoint.signature.name}"

        val context = RequestLoggingContext.currentOrNull()
        val correlationInfo = context?.let { "[${it.correlationId}]" } ?: "[No-Correlation]"

        val startTime = System.currentTimeMillis()

        try {
            val result = joinPoint.proceed()
            val executionTime = System.currentTimeMillis() - startTime

            if (executionTime > logPerformance.threshold) {
                if (logPerformance.includeArgs) {
                    val args = joinPoint.args.joinToString(", ") { it?.toString() ?: "null" }
                    logMessage(logger, logPerformance.level,
                        "$correlationInfo Performance warning: $methodName took ${executionTime}ms (threshold: ${logPerformance.threshold}ms) with args: [$args]")
                } else {
                    logMessage(logger, logPerformance.level,
                        "$correlationInfo Performance warning: $methodName took ${executionTime}ms (threshold: ${logPerformance.threshold}ms)")
                }
            }

            return result
        } catch (e: Exception) {
            throw e
        }
    }

    private fun logMessage(logger: org.slf4j.Logger, level: LogLevel, message: String) {
        when (level) {
            LogLevel.TRACE -> logger.trace(message)
            LogLevel.DEBUG -> logger.debug(message)
            LogLevel.INFO -> logger.info(message)
            LogLevel.WARN -> logger.warn(message)
            LogLevel.ERROR -> logger.error(message)
        }
    }
}