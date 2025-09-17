package com.joowons.foundation.starter

import com.joowons.foundation.web.GlobalExceptionHandler
import com.joowons.foundation.web.EnhancedGlobalExceptionHandler
import com.joowons.foundation.web.controller.ControllerLifecycleAspect
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.EnableAspectJAutoProxy

@Configuration
@ConditionalOnProperty(
    prefix = "joowons.foundation.web",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true
)
@EnableAspectJAutoProxy
class WebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.web",
        name = ["global-exception-handling"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun globalExceptionHandler(): GlobalExceptionHandler {
        return EnhancedGlobalExceptionHandler()
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.web",
        name = ["controller-lifecycle"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun controllerLifecycleAspect(): ControllerLifecycleAspect {
        return ControllerLifecycleAspect()
    }
}