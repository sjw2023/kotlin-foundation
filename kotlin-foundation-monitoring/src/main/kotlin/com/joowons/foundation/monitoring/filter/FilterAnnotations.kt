package com.joowons.foundation.monitoring.filter

/**
 * Annotation for controlling filter-level logging behavior
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class LoggedFilter(
    /**
     * Logging level for filter operations
     */
    val level: LogLevel = LogLevel.INFO,

    /**
     * Include request/response body in logs
     */
    val includeBody: Boolean = false,

    /**
     * Include HTTP headers in logs
     */
    val includeHeaders: Boolean = false,

    /**
     * Maximum body size to log (in bytes)
     */
    val bodySizeLimit: Int = 1024,

    /**
     * Headers to exclude from logging for security
     */
    val excludeHeaders: Array<String> = ["Authorization", "Cookie", "Set-Cookie"],

    /**
     * Enable/disable this filter logging
     */
    val enabled: Boolean = true,

    /**
     * Custom description for the filter operation
     */
    val description: String = ""
)

/**
 * Annotation for HTTP request/response body logging with sanitization
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequestBodyLogged(
    /**
     * Maximum size of body to log (in bytes)
     */
    val maxSize: Int = 1024,

    /**
     * Pretty-format JSON bodies
     */
    val prettify: Boolean = true,

    /**
     * Fields to sanitize in request/response bodies
     */
    val sanitizeFields: Array<String> = ["password", "token", "secret", "authorization", "apiKey"],

    /**
     * Log request body
     */
    val logRequest: Boolean = true,

    /**
     * Log response body
     */
    val logResponse: Boolean = true,

    /**
     * Content types to log (empty means all)
     */
    val contentTypes: Array<String> = ["application/json", "application/xml", "text/plain"],

    /**
     * Replacement text for sanitized fields
     */
    val sanitizationReplacement: String = "***SANITIZED***"
)

/**
 * Annotation for security event logging
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class SecurityLogged(
    /**
     * Types of security events to log
     */
    val events: Array<SecurityEvent> = [SecurityEvent.AUTHENTICATION, SecurityEvent.AUTHORIZATION],

    /**
     * Include user details in security logs
     */
    val includeUserDetails: Boolean = true,

    /**
     * Include user permissions/roles in logs
     */
    val includePermissions: Boolean = false,

    /**
     * Include request details in security logs
     */
    val includeRequestDetails: Boolean = true,

    /**
     * Log successful security events
     */
    val logSuccess: Boolean = true,

    /**
     * Log failed security events
     */
    val logFailure: Boolean = true,

    /**
     * Logging level for security events
     */
    val level: LogLevel = LogLevel.INFO
)

/**
 * Types of security events that can be logged
 */
enum class SecurityEvent {
    AUTHENTICATION,
    AUTHORIZATION,
    ACCESS_DENIED,
    SESSION_CREATED,
    SESSION_DESTROYED,
    PASSWORD_CHANGE,
    ACCOUNT_LOCKED,
    SUSPICIOUS_ACTIVITY
}

/**
 * Annotation for correlation tracking across layers
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class CorrelationTracked(
    /**
     * Propagate correlation context to async operations
     */
    val propagateToAsync: Boolean = false,

    /**
     * Create new distributed tracing span
     */
    val createNewSpan: Boolean = false,

    /**
     * Include stack trace in correlation logs
     */
    val includeStackTrace: Boolean = false,

    /**
     * Custom operation name for tracing
     */
    val operationName: String = "",

    /**
     * Additional tags for the correlation context
     */
    val tags: Array<String> = [],

    /**
     * Log correlation context changes
     */
    val logContextChanges: Boolean = false
)

/**
 * Annotation for performance tracking with thresholds
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class PerformanceTracked(
    /**
     * Performance threshold in milliseconds
     */
    val threshold: Long = 1000,

    /**
     * Log all executions regardless of threshold
     */
    val logAllExecutions: Boolean = false,

    /**
     * Include execution statistics
     */
    val includeStats: Boolean = true,

    /**
     * Track memory usage
     */
    val trackMemory: Boolean = false,

    /**
     * Logging level for performance warnings
     */
    val level: LogLevel = LogLevel.WARN
)

/**
 * Enhanced logging levels
 */
enum class LogLevel {
    TRACE, DEBUG, INFO, WARN, ERROR
}