package com.joowons.foundation.monitoring.context

import java.time.LocalDateTime
import java.util.*

/**
 * Thread-local context that provides correlation tracking and request information
 * across all architectural layers. Available from HTTP filters to data repositories.
 */
data class RequestLoggingContext(
    val correlationId: String,
    val requestId: String,
    val userId: String?,
    val ipAddress: String,
    val userAgent: String?,
    val httpMethod: String,
    val requestUri: String,
    val startTime: Long,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val traceId: String? = null,
    val spanId: String? = null,
    val parentSpanId: String? = null,
    val customAttributes: MutableMap<String, Any> = mutableMapOf()
) {
    companion object {
        private val CONTEXT = ThreadLocal<RequestLoggingContext>()

        /**
         * Set the logging context for the current thread
         */
        fun set(context: RequestLoggingContext) = CONTEXT.set(context)

        /**
         * Get the current logging context, throws exception if not available
         */
        fun current(): RequestLoggingContext = CONTEXT.get()
            ?: throw IllegalStateException("No logging context available. Ensure LoggingContextFilter is properly configured.")

        /**
         * Get the current logging context or null if not available
         */
        fun currentOrNull(): RequestLoggingContext? = CONTEXT.get()

        /**
         * Clear the logging context for the current thread
         */
        fun clear() = CONTEXT.remove()

        /**
         * Check if logging context is available
         */
        fun isAvailable(): Boolean = CONTEXT.get() != null
    }

    /**
     * Add custom attribute to the context
     */
    fun withAttribute(key: String, value: Any): RequestLoggingContext {
        customAttributes[key] = value
        return this
    }

    /**
     * Add distributed tracing information
     */
    fun withSpan(traceId: String, spanId: String, parentSpanId: String? = null): RequestLoggingContext {
        return copy(traceId = traceId, spanId = spanId, parentSpanId = parentSpanId)
    }

    /**
     * Get execution duration from start time
     */
    fun getExecutionDuration(): Long = System.currentTimeMillis() - startTime

    /**
     * Get correlation information as formatted string
     */
    fun getCorrelationInfo(): String = "Correlation-ID: $correlationId | Request-ID: $requestId"

    /**
     * Get user context information
     */
    fun getUserContext(): String = userId?.let { "User: $it" } ?: "Anonymous"

    /**
     * Get HTTP context information
     */
    fun getHttpContext(): String = "$httpMethod $requestUri from $ipAddress"
}

/**
 * Utility class for generating correlation IDs
 */
object CorrelationIdGenerator {

    /**
     * Generate a short, readable correlation ID
     */
    fun generate(): String {
        val timestamp = System.currentTimeMillis().toString().takeLast(6)
        val random = UUID.randomUUID().toString().substring(0, 8)
        return "REQ-$timestamp-$random"
    }

    /**
     * Generate a simple UUID-based correlation ID
     */
    fun generateUuid(): String = UUID.randomUUID().toString()

    /**
     * Generate a correlation ID with custom prefix
     */
    fun generateWithPrefix(prefix: String): String {
        val random = UUID.randomUUID().toString().substring(0, 8)
        return "$prefix-$random"
    }
}