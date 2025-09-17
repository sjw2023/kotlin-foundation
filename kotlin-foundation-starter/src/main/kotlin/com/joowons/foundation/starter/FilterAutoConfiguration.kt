package com.joowons.foundation.starter

import com.joowons.foundation.monitoring.filter.*
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Auto-configuration for HTTP filters providing comprehensive request lifecycle logging.
 * Registers filters in proper order to ensure correlation context availability and
 * complete request visibility from HTTP entry to response.
 */
@Configuration
@EnableConfigurationProperties(FilterLoggingProperties::class)
@ConditionalOnProperty(
    prefix = "joowons.foundation.monitoring",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true
)
class FilterAutoConfiguration(
    private val properties: FilterLoggingProperties
) {

    @Bean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.monitoring.filters",
        name = ["logging-context"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun loggingContextFilterRegistration(): FilterRegistrationBean<LoggingContextFilter> {
        return FilterRegistrationBean<LoggingContextFilter>().apply {
            filter = LoggingContextFilter()
            order = FilterOrder.LOGGING_CONTEXT
            urlPatterns = properties.urlPatterns
            setName("loggingContextFilter")
        }
    }

    @Bean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.monitoring.filters",
        name = ["request-logging"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun requestLoggingFilterRegistration(): FilterRegistrationBean<RequestLoggingFilter> {
        return FilterRegistrationBean<RequestLoggingFilter>().apply {
            filter = RequestLoggingFilter()
            order = FilterOrder.REQUEST_LOGGING
            urlPatterns = properties.apiUrlPatterns
            setName("requestLoggingFilter")
        }
    }

    @Bean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.monitoring.filters",
        name = ["response-logging"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun responseLoggingFilterRegistration(): FilterRegistrationBean<ResponseLoggingFilter> {
        return FilterRegistrationBean<ResponseLoggingFilter>().apply {
            filter = ResponseLoggingFilter()
            order = FilterOrder.RESPONSE_LOGGING
            urlPatterns = properties.apiUrlPatterns
            setName("responseLoggingFilter")
        }
    }

    @Bean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.monitoring.filters",
        name = ["exception-logging"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun exceptionLoggingFilterRegistration(): FilterRegistrationBean<ExceptionLoggingFilter> {
        return FilterRegistrationBean<ExceptionLoggingFilter>().apply {
            filter = ExceptionLoggingFilter()
            order = FilterOrder.EXCEPTION_LOGGING
            urlPatterns = properties.urlPatterns
            setName("exceptionLoggingFilter")
        }
    }

    @Bean
    @ConditionalOnProperty(
        prefix = "joowons.foundation.monitoring.filters",
        name = ["performance-logging"],
        havingValue = "true",
        matchIfMissing = true
    )
    fun performanceLoggingFilterRegistration(): FilterRegistrationBean<PerformanceLoggingFilter> {
        return FilterRegistrationBean<PerformanceLoggingFilter>().apply {
            filter = PerformanceLoggingFilter()
            order = FilterOrder.PERFORMANCE_LOGGING
            urlPatterns = properties.apiUrlPatterns
            setName("performanceLoggingFilter")
        }
    }
}