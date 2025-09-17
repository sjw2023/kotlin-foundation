package com.joowons.foundation.monitoring.filter

import com.joowons.foundation.monitoring.context.CorrelationIdGenerator
import com.joowons.foundation.monitoring.context.RequestLoggingContext
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.security.Principal

/**
 * Primary filter that initializes the logging context for each HTTP request.
 * This filter runs first in the chain to ensure correlation context is available
 * to all subsequent filters and application layers.
 */
@Component
@Order(FilterOrder.LOGGING_CONTEXT)
class LoggingContextFilter : OncePerRequestFilter() {

    private val logger = LoggerFactory.getLogger(LoggingContextFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val correlationId = extractOrGenerateCorrelationId(request)
        val context = createLoggingContext(request, correlationId)

        // Set correlation ID in response header for client tracking
        response.setHeader("X-Correlation-ID", correlationId)

        // Set context for current thread
        RequestLoggingContext.set(context)

        logger.debug("🔗 Logging context initialized: ${context.getCorrelationInfo()}")

        try {
            filterChain.doFilter(request, response)
        } finally {
            logger.debug("🔗 Clearing logging context: ${context.getCorrelationInfo()}")
            RequestLoggingContext.clear()
        }
    }

    private fun extractOrGenerateCorrelationId(request: HttpServletRequest): String {
        return request.getHeader("X-Correlation-ID")
            ?: request.getHeader("X-Request-ID")
            ?: CorrelationIdGenerator.generate()
    }

    private fun createLoggingContext(request: HttpServletRequest, correlationId: String): RequestLoggingContext {
        return RequestLoggingContext(
            correlationId = correlationId,
            requestId = CorrelationIdGenerator.generateUuid(),
            userId = extractUserId(request),
            ipAddress = extractClientIpAddress(request),
            userAgent = request.getHeader("User-Agent"),
            httpMethod = request.method,
            requestUri = buildRequestUri(request),
            startTime = System.currentTimeMillis()
        )
    }

    private fun extractUserId(request: HttpServletRequest): String? {
        // Try multiple ways to extract user ID
        return request.userPrincipal?.name
            ?: request.getHeader("X-User-ID")
            ?: request.getAttribute("userId") as? String
    }

    private fun extractClientIpAddress(request: HttpServletRequest): String {
        val xForwardedFor = request.getHeader("X-Forwarded-For")
        if (!xForwardedFor.isNullOrBlank()) {
            return xForwardedFor.split(",").first().trim()
        }

        val xRealIp = request.getHeader("X-Real-IP")
        if (!xRealIp.isNullOrBlank()) {
            return xRealIp
        }

        return request.remoteAddr ?: "unknown"
    }

    private fun buildRequestUri(request: HttpServletRequest): String {
        val uri = request.requestURI
        val queryString = request.queryString
        return if (queryString.isNullOrBlank()) uri else "$uri?$queryString"
    }
}

/**
 * Filter execution order constants to ensure proper filter chain sequencing
 */
object FilterOrder {
    const val LOGGING_CONTEXT = -100
    const val SECURITY_LOGGING = -90
    const val REQUEST_LOGGING = -80
    const val PERFORMANCE_LOGGING = -70
    const val EXCEPTION_LOGGING = Int.MAX_VALUE - 100
    const val RESPONSE_LOGGING = Int.MAX_VALUE - 10
}