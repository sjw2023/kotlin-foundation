package com.joowons.foundation.starter

import com.joowons.foundation.monitoring.BusinessMetrics
import com.joowons.foundation.monitoring.DTOAuditAspect
import com.joowons.foundation.monitoring.LoggingAspect
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.EnableAspectJAutoProxy
import org.springframework.context.annotation.Import

@Configuration
@ConditionalOnProperty(
    prefix = "joowons.foundation.monitoring",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true
)
@EnableAspectJAutoProxy
@Import(FilterAutoConfiguration::class, LoggingAutoConfiguration::class)
class MonitoringAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.monitoring",
        name = ["performance-logging"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun loggingAspect(): LoggingAspect {
        return LoggingAspect()
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(MeterRegistry::class)
    @ConditionalOnProperty(
        prefix = "joowons.foundation.monitoring",
        name = ["metrics-collection"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun businessMetrics(meterRegistry: MeterRegistry): BusinessMetrics {
        return BusinessMetrics(meterRegistry)
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.monitoring",
        name = ["dto-audit"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun dtoAuditAspect(): DTOAuditAspect {
        return DTOAuditAspect()
    }
}