package com.joowons.foundation.starter

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Configuration

@Configuration
@ConditionalOnProperty(
    prefix = "joowons.foundation.data",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true
)
class DataAutoConfiguration {
    // Data-specific configurations will be added here
    // For now, this provides the basic structure
}