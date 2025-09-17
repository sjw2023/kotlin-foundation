package com.joowons.foundation.monitoring.aspect

import com.joowons.foundation.monitoring.Loggable
import com.joowons.foundation.monitoring.LogLevel
import com.joowons.foundation.monitoring.context.RequestLoggingContext
import com.joowons.foundation.monitoring.filter.CorrelationTracked
import com.joowons.foundation.monitoring.filter.PerformanceTracked
import com.joowons.foundation.monitoring.filter.LogLevel as FilterLogLevel
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * Enhanced AOP aspect that integrates correlation context with method-level logging.
 * Provides unified logging across all architectural layers with correlation tracking.
 */
@Aspect
@Component
class UnifiedLoggingAspect {

    @Around("@annotation(loggable)")
    fun logWithCorrelation(joinPoint: ProceedingJoinPoint, loggable: Loggable): Any? {
        val context = RequestLoggingContext.currentOrNull()
        val logger = LoggerFactory.getLogger(joinPoint.target::class.java)
        val methodName = "${joinPoint.signature.declaringTypeName}.${joinPoint.signature.name}"

        val startTime = System.currentTimeMillis()
        val correlationInfo = context?.let { "Correlation-ID: ${it.correlationId}" } ?: "No correlation context"
        val layerEmoji = getLayerEmoji(joinPoint.signature.declaringTypeName)

        try {
            if (loggable.includeArgs) {
                val args = joinPoint.args.joinToString(", ") { sanitizeArgument(it) }
                logMessage(logger, convertLogLevel(loggable.level), "$layerEmoji $correlationInfo | Executing: $methodName with args: [$args]")
            } else {
                logMessage(logger, convertLogLevel(loggable.level), "$layerEmoji $correlationInfo | Executing: $methodName")
            }

            val result = joinPoint.proceed()
            val executionTime = System.currentTimeMillis() - startTime

            if (loggable.includeResult && loggable.includeExecutionTime) {
                logMessage(logger, convertLogLevel(loggable.level), "✅ $correlationInfo | Completed: $methodName in ${executionTime}ms with result: ${sanitizeResult(result)}")
            } else if (loggable.includeResult) {
                logMessage(logger, convertLogLevel(loggable.level), "✅ $correlationInfo | Completed: $methodName with result: ${sanitizeResult(result)}")
            } else if (loggable.includeExecutionTime) {
                logMessage(logger, convertLogLevel(loggable.level), "✅ $correlationInfo | Completed: $methodName in ${executionTime}ms")
            } else {
                logMessage(logger, convertLogLevel(loggable.level), "✅ $correlationInfo | Completed: $methodName")
            }

            return result
        } catch (e: Exception) {
            val executionTime = System.currentTimeMillis() - startTime
            logMessage(logger, FilterLogLevel.ERROR, "🚨 $correlationInfo | Failed: $methodName in ${executionTime}ms with error: ${e.message}", e)
            throw e
        }
    }

    @Around("@annotation(correlationTracked)")
    fun trackCorrelation(joinPoint: ProceedingJoinPoint, correlationTracked: CorrelationTracked): Any? {
        val context = RequestLoggingContext.currentOrNull()
        val logger = LoggerFactory.getLogger(joinPoint.target::class.java)
        val methodName = "${joinPoint.signature.declaringTypeName}.${joinPoint.signature.name}"

        if (correlationTracked.logContextChanges && context != null) {
            logger.debug("🔗 Correlation context available for $methodName: ${context.getCorrelationInfo()}")
        }

        val operationName = correlationTracked.operationName.ifEmpty { methodName }

        try {
            // Add custom attributes if specified
            correlationTracked.tags.forEach { tag ->
                context?.withAttribute("tag", tag)
            }

            if (correlationTracked.createNewSpan && context != null) {
                val spanId = generateSpanId()
                val updatedContext = context.withSpan(
                    traceId = context.traceId ?: generateTraceId(),
                    spanId = spanId,
                    parentSpanId = context.spanId
                )
                RequestLoggingContext.set(updatedContext)
                logger.debug("🔗 Created new span: $spanId for operation: $operationName")
            }

            return joinPoint.proceed()
        } catch (e: Exception) {
            if (correlationTracked.includeStackTrace) {
                logger.error("🚨 Exception in correlated operation $operationName", e)
            }
            throw e
        }
    }

    @Around("@annotation(performanceTracked)")
    fun trackPerformance(joinPoint: ProceedingJoinPoint, performanceTracked: PerformanceTracked): Any? {
        val context = RequestLoggingContext.currentOrNull()
        val logger = LoggerFactory.getLogger(joinPoint.target::class.java)
        val methodName = "${joinPoint.signature.declaringTypeName}.${joinPoint.signature.name}"
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"

        val startTime = System.currentTimeMillis()
        val startMemory = if (performanceTracked.trackMemory) getUsedMemory() else 0L

        try {
            val result = joinPoint.proceed()
            val executionTime = System.currentTimeMillis() - startTime
            val memoryUsed = if (performanceTracked.trackMemory) getUsedMemory() - startMemory else 0L

            if (performanceTracked.logAllExecutions || executionTime > performanceTracked.threshold) {
                val performanceMessage = buildPerformanceMessage(
                    correlationInfo, methodName, executionTime, memoryUsed,
                    performanceTracked.includeStats, performanceTracked.trackMemory
                )
                logMessage(logger, performanceTracked.level, performanceMessage)
            }

            return result
        } catch (e: Exception) {
            val executionTime = System.currentTimeMillis() - startTime
            logMessage(logger, FilterLogLevel.ERROR, "🚨 $correlationInfo | Performance tracking failed for $methodName in ${executionTime}ms: ${e.message}")
            throw e
        }
    }

    private fun getLayerEmoji(className: String): String {
        return when {
            className.contains("Controller") -> "🎮"
            className.contains("Service") -> "🔧"
            className.contains("Repository") -> "💾"
            className.contains("Handler") -> "📡"
            className.contains("Gateway") -> "🌉"
            className.contains("Filter") -> "🔍"
            else -> "⚙️"
        }
    }

    private fun sanitizeArgument(arg: Any?): String {
        return when {
            arg == null -> "null"
            arg.toString().length > 100 -> "${arg.toString().substring(0, 100)}..."
            arg.toString().contains("password", ignoreCase = true) -> "***SANITIZED***"
            arg.toString().contains("token", ignoreCase = true) -> "***SANITIZED***"
            arg.toString().contains("secret", ignoreCase = true) -> "***SANITIZED***"
            else -> arg.toString()
        }
    }

    private fun sanitizeResult(result: Any?): String {
        return when {
            result == null -> "null"
            result.toString().length > 200 -> "${result.toString().substring(0, 200)}..."
            else -> result.toString()
        }
    }

    private fun buildPerformanceMessage(
        correlationInfo: String,
        methodName: String,
        executionTime: Long,
        memoryUsed: Long,
        includeStats: Boolean,
        trackMemory: Boolean
    ): String {
        val emoji = when {
            executionTime > 5000 -> "🚨"
            executionTime > 2000 -> "⚠️"
            executionTime > 1000 -> "🐌"
            else -> "⚡"
        }

        return buildString {
            append("$emoji Performance Tracking\n")
            append("$correlationInfo\n")
            append("Method: $methodName\n")
            append("Duration: ${executionTime}ms")

            if (trackMemory) {
                append("\nMemory: ${memoryUsed}KB")
            }

            if (includeStats) {
                append("\nThread: ${Thread.currentThread().name}")
                append("\nActive-Threads: ${Thread.activeCount()}")
            }
        }
    }

    private fun getUsedMemory(): Long {
        val runtime = Runtime.getRuntime()
        return (runtime.totalMemory() - runtime.freeMemory()) / 1024
    }

    private fun generateTraceId(): String = java.util.UUID.randomUUID().toString()
    private fun generateSpanId(): String = java.util.UUID.randomUUID().toString().substring(0, 16)

    private fun convertLogLevel(logLevel: LogLevel): FilterLogLevel {
        return when (logLevel) {
            LogLevel.TRACE -> FilterLogLevel.TRACE
            LogLevel.DEBUG -> FilterLogLevel.DEBUG
            LogLevel.INFO -> FilterLogLevel.INFO
            LogLevel.WARN -> FilterLogLevel.WARN
            LogLevel.ERROR -> FilterLogLevel.ERROR
        }
    }

    private fun logMessage(logger: org.slf4j.Logger, level: FilterLogLevel, message: String, throwable: Throwable? = null) {
        when (level) {
            FilterLogLevel.TRACE -> logger.trace(message, throwable)
            FilterLogLevel.DEBUG -> logger.debug(message, throwable)
            FilterLogLevel.INFO -> logger.info(message, throwable)
            FilterLogLevel.WARN -> logger.warn(message, throwable)
            FilterLogLevel.ERROR -> logger.error(message, throwable)
        }
    }
}