package com.joowons.foundation.starter

import com.joowons.foundation.monitoring.aspect.UnifiedLoggingAspect
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.EnableAspectJAutoProxy

/**
 * Auto-configuration for comprehensive logging infrastructure including
 * both filter-based HTTP logging and AOP method-level logging with
 * unified correlation context support.
 */
@Configuration
@EnableAspectJAutoProxy
@EnableConfigurationProperties(LoggingProperties::class)
@ConditionalOnProperty(
    prefix = "joowons.foundation.monitoring",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true
)
class LoggingAutoConfiguration(
    private val properties: LoggingProperties
) {

    @Bean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.monitoring.aop",
        name = ["unified-logging"],
        havingValue = "true",
        matchIfMissing = true
    )
    @ConditionalOnClass(name = ["org.aspectj.lang.annotation.Aspect"])
    fun unifiedLoggingAspect(): UnifiedLoggingAspect {
        return UnifiedLoggingAspect()
    }
}

/**
 * Configuration properties for the comprehensive logging system
 */
@ConfigurationProperties(prefix = "joowons.foundation.monitoring")
data class LoggingProperties(
    /**
     * Enable monitoring and logging
     */
    var enabled: Boolean = true,

    /**
     * Performance logging configuration
     */
    var performanceLogging: Boolean = true,

    /**
     * Metrics collection configuration
     */
    var metricsCollection: Boolean = true,

    /**
     * DTO audit logging configuration
     */
    var dtoAudit: Boolean = true,

    /**
     * AOP configuration
     */
    var aop: AopConfig = AopConfig(),

    /**
     * Context configuration
     */
    var context: ContextConfig = ContextConfig()
)

/**
 * AOP-specific configuration
 */
data class AopConfig(
    /**
     * Enable unified logging aspect
     */
    var unifiedLogging: Boolean = true,

    /**
     * Enable correlation tracking
     */
    var correlationTracking: Boolean = true,

    /**
     * Enable performance tracking
     */
    var performanceTracking: Boolean = true,

    /**
     * Enable security logging
     */
    var securityLogging: Boolean = true,

    /**
     * Enable cross-layer context
     */
    var crossLayerContext: Boolean = true
)

/**
 * Logging context configuration
 */
data class ContextConfig(
    /**
     * Correlation ID configuration
     */
    var correlationId: CorrelationIdConfig = CorrelationIdConfig(),

    /**
     * Request body logging configuration
     */
    var requestBodyLogging: BodyLoggingConfig = BodyLoggingConfig(),

    /**
     * Response body logging configuration
     */
    var responseBodyLogging: BodyLoggingConfig = BodyLoggingConfig()
)

/**
 * Correlation ID configuration
 */
data class CorrelationIdConfig(
    var enabled: Boolean = true,
    var headerName: String = "X-Correlation-ID",
    var generateIfMissing: Boolean = true
)

/**
 * Body logging configuration
 */
data class BodyLoggingConfig(
    var enabled: Boolean = true,
    var maxSize: Int = 1024,
    var prettify: Boolean = true,
    var sanitizeFields: List<String> = listOf(
        "password", "token", "secret", "authorization"
    )
)