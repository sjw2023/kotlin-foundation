package com.joowons.foundation.starter

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Configuration properties for filter-based logging infrastructure.
 * Provides fine-grained control over filter behavior and URL patterns.
 */
@ConfigurationProperties(prefix = "joowons.foundation.monitoring.filters")
data class FilterLoggingProperties(
    /**
     * Enable filter-based logging
     */
    var enabled: Boolean = true,

    /**
     * URL patterns for all filters (default: all requests)
     */
    var urlPatterns: List<String> = listOf("/*"),

    /**
     * URL patterns for API-specific filters
     */
    var apiUrlPatterns: List<String> = listOf("/api/*"),

    /**
     * URL patterns to exclude from logging
     */
    var excludePatterns: List<String> = listOf(
        "/actuator/health",
        "/static/*",
        "/css/*",
        "/js/*",
        "/images/*",
        "*.ico"
    ),

    /**
     * Logging context filter configuration
     */
    var loggingContext: LoggingContextConfig = LoggingContextConfig(),

    /**
     * Request logging filter configuration
     */
    var requestLogging: RequestLoggingConfig = RequestLoggingConfig(),

    /**
     * Response logging filter configuration
     */
    var responseLogging: ResponseLoggingConfig = ResponseLoggingConfig(),

    /**
     * Exception logging filter configuration
     */
    var exceptionLogging: ExceptionLoggingConfig = ExceptionLoggingConfig(),

    /**
     * Performance logging filter configuration
     */
    var performanceLogging: PerformanceLoggingConfig = PerformanceLoggingConfig()
)

/**
 * Configuration for logging context filter
 */
data class LoggingContextConfig(
    var enabled: Boolean = true,
    var correlationIdHeader: String = "X-Correlation-ID",
    var generateIfMissing: Boolean = true,
    var includeUserId: Boolean = true,
    var includeClientIp: Boolean = true,
    var includeUserAgent: Boolean = true
)

/**
 * Configuration for request logging filter
 */
data class RequestLoggingConfig(
    var enabled: Boolean = true,
    var includeHeaders: Boolean = true,
    var includeBody: Boolean = true,
    var includeParameters: Boolean = true,
    var maxBodySize: Int = 1024,
    var sanitizeFields: List<String> = listOf(
        "password", "token", "secret", "authorization", "apikey"
    ),
    var sensitiveHeaders: List<String> = listOf(
        "authorization", "cookie", "set-cookie", "x-api-key", "x-auth-token"
    )
)

/**
 * Configuration for response logging filter
 */
data class ResponseLoggingConfig(
    var enabled: Boolean = true,
    var includeHeaders: Boolean = true,
    var includeBody: Boolean = true,
    var maxBodySize: Int = 1024,
    var logSlowRequests: Boolean = true,
    var slowRequestThreshold: Long = 2000, // milliseconds
    var sanitizeFields: List<String> = listOf(
        "password", "token", "secret", "authorization", "apikey"
    )
)

/**
 * Configuration for exception logging filter
 */
data class ExceptionLoggingConfig(
    var enabled: Boolean = true,
    var includeStackTrace: Boolean = true,
    var stackTraceLimit: Int = 3,
    var logIOExceptions: Boolean = true,
    var logSecurityExceptions: Boolean = true,
    var logValidationExceptions: Boolean = true
)

/**
 * Configuration for performance logging filter
 */
data class PerformanceLoggingConfig(
    var enabled: Boolean = true,
    var slowRequestThreshold: Long = 2000, // milliseconds
    var verySlowRequestThreshold: Long = 5000, // milliseconds
    var includeMemoryStats: Boolean = true,
    var includeThreadStats: Boolean = true,
    var logAllRequests: Boolean = false
)