package com.joowons.foundation.monitoring.filter

import com.joowons.foundation.monitoring.context.RequestLoggingContext
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.web.util.ContentCachingRequestWrapper
import java.io.IOException
import java.nio.charset.StandardCharsets

/**
 * Filter for logging incoming HTTP requests with detailed information
 * including headers, body content, and request parameters.
 */
@Component
@Order(FilterOrder.REQUEST_LOGGING)
@LoggedFilter(level = LogLevel.INFO, includeBody = true, includeHeaders = true)
class RequestLoggingFilter : OncePerRequestFilter() {

    private val logger = LoggerFactory.getLogger(RequestLoggingFilter::class.java)

    companion object {
        private const val MAX_BODY_SIZE = 1024
        private val SENSITIVE_HEADERS = setOf(
            "authorization", "cookie", "set-cookie", "x-api-key", "x-auth-token"
        )
        private val SENSITIVE_PARAMS = setOf(
            "password", "token", "secret", "apikey", "authorization"
        )
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val wrappedRequest = ContentCachingRequestWrapper(request)
        val context = RequestLoggingContext.currentOrNull()

        logIncomingRequest(wrappedRequest, context)

        try {
            filterChain.doFilter(wrappedRequest, response)
        } catch (e: Exception) {
            logRequestException(wrappedRequest, context, e)
            throw e
        }
    }

    private fun logIncomingRequest(request: ContentCachingRequestWrapper, context: RequestLoggingContext?) {
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"

        logger.info("""
            🔄 HTTP Request Started
            $correlationInfo
            Method: ${request.method}
            URI: ${request.requestURI}
            Query: ${request.queryString ?: "none"}
            Content-Type: ${request.contentType ?: "none"}
            Content-Length: ${request.contentLength}
            Remote-Addr: ${request.remoteAddr}
            User-Agent: ${getSafeHeader(request, "User-Agent")}
            Headers: ${getFilteredHeaders(request)}
            Parameters: ${getFilteredParameters(request)}
            Body: ${getRequestBody(request)}
        """.trimIndent())
    }

    private fun logRequestException(
        request: ContentCachingRequestWrapper,
        context: RequestLoggingContext?,
        exception: Exception
    ) {
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"

        logger.error("""
            🚨 Request Failed in Filter Chain
            $correlationInfo
            Method: ${request.method}
            URI: ${request.requestURI}
            Exception: ${exception.javaClass.simpleName}
            Message: ${exception.message}
        """.trimIndent(), exception)
    }

    private fun getFilteredHeaders(request: HttpServletRequest): Map<String, String> {
        return request.headerNames.asSequence()
            .associateWith { headerName ->
                if (SENSITIVE_HEADERS.contains(headerName.lowercase())) {
                    "***SANITIZED***"
                } else {
                    request.getHeader(headerName) ?: ""
                }
            }
            .filter { it.value.isNotEmpty() }
    }

    private fun getFilteredParameters(request: HttpServletRequest): Map<String, Array<String>> {
        return request.parameterMap
            .mapValues { (paramName, values) ->
                if (SENSITIVE_PARAMS.contains(paramName.lowercase())) {
                    arrayOf("***SANITIZED***")
                } else {
                    values
                }
            }
    }

    private fun getSafeHeader(request: HttpServletRequest, headerName: String): String {
        return if (SENSITIVE_HEADERS.contains(headerName.lowercase())) {
            "***SANITIZED***"
        } else {
            request.getHeader(headerName) ?: "none"
        }
    }

    private fun getRequestBody(request: ContentCachingRequestWrapper): String {
        return try {
            val content = request.contentAsByteArray
            if (content.isEmpty()) {
                "empty"
            } else {
                val bodyString = String(content, StandardCharsets.UTF_8)
                if (bodyString.length > MAX_BODY_SIZE) {
                    "${bodyString.substring(0, MAX_BODY_SIZE)}... (truncated)"
                } else {
                    sanitizeRequestBody(bodyString)
                }
            }
        } catch (e: Exception) {
            "Error reading body: ${e.message}"
        }
    }

    private fun sanitizeRequestBody(body: String): String {
        var sanitized = body
        SENSITIVE_PARAMS.forEach { field ->
            // Simple regex to replace sensitive field values in JSON
            val regex = """"$field"\s*:\s*"[^"]*"""".toRegex(RegexOption.IGNORE_CASE)
            sanitized = sanitized.replace(regex, """"$field":"***SANITIZED***"""")
        }
        return sanitized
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