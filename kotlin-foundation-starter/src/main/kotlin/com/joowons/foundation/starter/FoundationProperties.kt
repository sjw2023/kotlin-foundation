package com.joowons.foundation.starter

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "joowons.foundation")
data class FoundationProperties(
    val enabled: Boolean = true,
    val cqrs: CqrsProperties = CqrsProperties(),
    val web: WebProperties = WebProperties(),
    val data: DataProperties = DataProperties(),
    val monitoring: MonitoringProperties = MonitoringProperties()
)

data class CqrsProperties(
    val enabled: Boolean = true,
    val asyncCommands: Boolean = false
)

data class WebProperties(
    val enabled: Boolean = true,
    val standardizedResponses: Boolean = true,
    val globalExceptionHandling: Boolean = true,
    val controllerLifecycle: Boolean = true,
    val dtoValidation: Boolean = true
)

data class DataProperties(
    val enabled: Boolean = true,
    val domainEvents: Boolean = true,
    val optimisticLocking: Boolean = true
)

data class MonitoringProperties(
    val enabled: Boolean = true,
    val performanceLogging: Boolean = true,
    val metricsCollection: Boolean = true
)