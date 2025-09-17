package com.joowons.foundation.monitoring.filter

import com.joowons.foundation.monitoring.context.RequestLoggingContext
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.web.util.ContentCachingResponseWrapper
import java.nio.charset.StandardCharsets

/**
 * Filter for logging outgoing HTTP responses with detailed information
 * including status codes, headers, body content, and execution timing.
 */
@Component
@Order(FilterOrder.RESPONSE_LOGGING)
@LoggedFilter(level = LogLevel.INFO, includeBody = true, includeHeaders = true)
class ResponseLoggingFilter : OncePerRequestFilter() {

    private val logger = LoggerFactory.getLogger(ResponseLoggingFilter::class.java)

    companion object {
        private const val MAX_BODY_SIZE = 1024
        private val SENSITIVE_HEADERS = setOf(
            "set-cookie", "authorization", "x-auth-token"
        )
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val wrappedResponse = ContentCachingResponseWrapper(response)
        val context = RequestLoggingContext.currentOrNull()

        try {
            filterChain.doFilter(request, wrappedResponse)
        } finally {
            logOutgoingResponse(request, wrappedResponse, context)
            wrappedResponse.copyBodyToResponse()
        }
    }

    private fun logOutgoingResponse(
        request: HttpServletRequest,
        response: ContentCachingResponseWrapper,
        context: RequestLoggingContext?
    ) {
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"
        val duration = context?.getExecutionDuration() ?: -1
        val statusEmoji = getStatusEmoji(response.status)

        logger.info("""
            $statusEmoji HTTP Response Completed
            $correlationInfo
            Method: ${request.method}
            URI: ${request.requestURI}
            Status: ${response.status} (${getStatusText(response.status)})
            Duration: ${duration}ms
            Content-Type: ${response.contentType ?: "none"}
            Content-Length: ${response.contentSize}
            Headers: ${getFilteredResponseHeaders(response)}
            Body: ${getResponseBody(response)}
        """.trimIndent())

        // Log performance warnings for slow requests
        if (duration > 2000) {
            logger.warn("""
                ⚠️ Slow Request Detected
                $correlationInfo
                Duration: ${duration}ms
                URI: ${request.requestURI}
                Status: ${response.status}
            """.trimIndent())
        }
    }

    private fun getFilteredResponseHeaders(response: ContentCachingResponseWrapper): Map<String, String> {
        return response.headerNames
            .associateWith { headerName ->
                if (SENSITIVE_HEADERS.contains(headerName.lowercase())) {
                    "***SANITIZED***"
                } else {
                    response.getHeaders(headerName).joinToString(", ")
                }
            }
            .filter { it.value.isNotEmpty() }
    }

    private fun getResponseBody(response: ContentCachingResponseWrapper): String {
        return try {
            val content = response.contentAsByteArray
            if (content.isEmpty()) {
                "empty"
            } else {
                val bodyString = String(content, StandardCharsets.UTF_8)
                if (bodyString.length > MAX_BODY_SIZE) {
                    "${bodyString.substring(0, MAX_BODY_SIZE)}... (truncated)"
                } else {
                    sanitizeResponseBody(bodyString)
                }
            }
        } catch (e: Exception) {
            "Error reading response body: ${e.message}"
        }
    }

    private fun sanitizeResponseBody(body: String): String {
        var sanitized = body
        // Sanitize common sensitive fields in JSON responses
        val sensitiveFields = listOf("password", "token", "secret", "apiKey", "authorization")

        sensitiveFields.forEach { field ->
            val regex = """"$field"\s*:\s*"[^"]*"""".toRegex(RegexOption.IGNORE_CASE)
            sanitized = sanitized.replace(regex, """"$field":"***SANITIZED***"""")
        }
        return sanitized
    }

    private fun getStatusEmoji(status: Int): String {
        return when (status) {
            in 200..299 -> "✅"
            in 300..399 -> "↩️"
            in 400..499 -> "⚠️"
            in 500..599 -> "🚨"
            else -> "❓"
        }
    }

    private fun getStatusText(status: Int): String {
        return when (status) {
            200 -> "OK"
            201 -> "Created"
            204 -> "No Content"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            403 -> "Forbidden"
            404 -> "Not Found"
            409 -> "Conflict"
            422 -> "Unprocessable Entity"
            500 -> "Internal Server Error"
            502 -> "Bad Gateway"
            503 -> "Service Unavailable"
            else -> "HTTP $status"
        }
    }

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val uri = request.requestURI
        // Skip logging for health checks and static resources
        return uri.startsWith("/actuator/health") ||
                uri.startsWith("/static/") ||
                uri.startsWith("/css/") ||
                uri.startsWith("/js/") ||
                uri.startsWith("/images/") ||
                uri.endsWith(".ico")
    }
}