package com.joowons.foundation.starter

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Import

@AutoConfiguration
@ConditionalOnProperty(
    prefix = "joowons.foundation",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true
)
@EnableConfigurationProperties(FoundationProperties::class)
@Import(
    CqrsAutoConfiguration::class,
    WebAutoConfiguration::class,
    DataAutoConfiguration::class,
    MonitoringAutoConfiguration::class
)
class FoundationAutoConfiguration