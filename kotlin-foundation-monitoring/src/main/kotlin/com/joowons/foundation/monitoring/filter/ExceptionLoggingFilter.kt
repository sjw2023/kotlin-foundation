package com.joowons.foundation.monitoring.filter

import com.joowons.foundation.monitoring.context.RequestLoggingContext
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.io.IOException

/**
 * Filter for capturing and logging exceptions that occur anywhere in the filter chain
 * or before reaching the controller layer. This provides visibility into pre-controller failures.
 */
@Component
@Order(FilterOrder.EXCEPTION_LOGGING)
class ExceptionLoggingFilter : OncePerRequestFilter() {

    private val logger = LoggerFactory.getLogger(ExceptionLoggingFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val context = RequestLoggingContext.currentOrNull()
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"

        try {
            filterChain.doFilter(request, response)
        } catch (e: IOException) {
            logIOException(request, context, e)
            throw e
        } catch (e: SecurityException) {
            logSecurityException(request, context, e)
            throw e
        } catch (e: IllegalArgumentException) {
            logValidationException(request, context, e)
            throw e
        } catch (e: Exception) {
            logGenericException(request, context, e)
            throw e
        }
    }

    private fun logIOException(
        request: HttpServletRequest,
        context: RequestLoggingContext?,
        exception: IOException
    ) {
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"

        logger.error("""
            💥 I/O Exception in Filter Chain
            $correlationInfo
            Method: ${request.method}
            URI: ${request.requestURI}
            Exception: ${exception.javaClass.simpleName}
            Message: ${exception.message}
            Cause: ${exception.cause?.message ?: "none"}
            Client-IP: ${request.remoteAddr}
        """.trimIndent(), exception)
    }

    private fun logSecurityException(
        request: HttpServletRequest,
        context: RequestLoggingContext?,
        exception: SecurityException
    ) {
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"

        logger.error("""
            🔒 Security Exception in Filter Chain
            $correlationInfo
            Method: ${request.method}
            URI: ${request.requestURI}
            Exception: ${exception.javaClass.simpleName}
            Message: ${exception.message}
            User: ${request.userPrincipal?.name ?: "Anonymous"}
            Client-IP: ${request.remoteAddr}
            User-Agent: ${request.getHeader("User-Agent") ?: "unknown"}
        """.trimIndent(), exception)
    }

    private fun logValidationException(
        request: HttpServletRequest,
        context: RequestLoggingContext?,
        exception: IllegalArgumentException
    ) {
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"

        logger.warn("""
            ⚠️ Validation Exception in Filter Chain
            $correlationInfo
            Method: ${request.method}
            URI: ${request.requestURI}
            Exception: ${exception.javaClass.simpleName}
            Message: ${exception.message}
            Query-Params: ${getParameterInfo(request)}
        """.trimIndent())
    }

    private fun logGenericException(
        request: HttpServletRequest,
        context: RequestLoggingContext?,
        exception: Exception
    ) {
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"
        val duration = context?.getExecutionDuration() ?: -1

        logger.error("""
            🚨 Unexpected Exception in Filter Chain
            $correlationInfo
            Method: ${request.method}
            URI: ${request.requestURI}
            Duration: ${duration}ms
            Exception: ${exception.javaClass.simpleName}
            Message: ${exception.message}
            Cause: ${exception.cause?.message ?: "none"}
            Stack-Trace: ${getStackTraceInfo(exception)}
        """.trimIndent(), exception)
    }

    private fun getParameterInfo(request: HttpServletRequest): String {
        return if (request.parameterMap.isEmpty()) {
            "none"
        } else {
            request.parameterMap.entries
                .joinToString(", ") { (key, values) ->
                    "$key=${values.joinToString("|")}"
                }
        }
    }

    private fun getStackTraceInfo(exception: Exception): String {
        return exception.stackTrace
            .take(3) // Only show top 3 stack trace elements
            .joinToString(" -> ") {
                "${it.className}.${it.methodName}:${it.lineNumber}"
            }
    }

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        // This filter should run for all requests to catch any exceptions
        return false
    }
}