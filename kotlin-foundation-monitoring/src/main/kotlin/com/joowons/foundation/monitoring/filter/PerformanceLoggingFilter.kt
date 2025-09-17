package com.joowons.foundation.monitoring.filter

import com.joowons.foundation.monitoring.context.RequestLoggingContext
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Filter for tracking detailed performance metrics across the entire request lifecycle.
 * Measures filter overhead, memory usage, and provides performance insights.
 */
@Component
@Order(FilterOrder.PERFORMANCE_LOGGING)
@PerformanceTracked(threshold = 1000, logAllExecutions = false, includeStats = true)
class PerformanceLoggingFilter : OncePerRequestFilter() {

    private val logger = LoggerFactory.getLogger(PerformanceLoggingFilter::class.java)

    companion object {
        private const val SLOW_REQUEST_THRESHOLD = 2000L // 2 seconds
        private const val VERY_SLOW_REQUEST_THRESHOLD = 5000L // 5 seconds
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val context = RequestLoggingContext.currentOrNull()
        val performanceMetrics = PerformanceMetrics.start()

        try {
            filterChain.doFilter(request, response)
        } finally {
            val metrics = performanceMetrics.finish()
            logPerformanceMetrics(request, response, context, metrics)
        }
    }

    private fun logPerformanceMetrics(
        request: HttpServletRequest,
        response: HttpServletResponse,
        context: RequestLoggingContext?,
        metrics: PerformanceMetrics
    ) {
        val correlationInfo = context?.getCorrelationInfo() ?: "No correlation context"
        val severity = getPerformanceSeverity(metrics.totalDuration)

        when (severity) {
            PerformanceSeverity.NORMAL -> logNormalPerformance(request, correlationInfo, metrics)
            PerformanceSeverity.SLOW -> logSlowPerformance(request, response, correlationInfo, metrics)
            PerformanceSeverity.VERY_SLOW -> logVerySlowPerformance(request, response, correlationInfo, metrics)
        }
    }

    private fun logNormalPerformance(
        request: HttpServletRequest,
        correlationInfo: String,
        metrics: PerformanceMetrics
    ) {
        logger.debug("""
            ⚡ Performance Metrics
            $correlationInfo
            URI: ${request.requestURI}
            Total-Duration: ${metrics.totalDuration}ms
            Memory-Used: ${metrics.memoryUsed}KB
            Thread: ${Thread.currentThread().name}
        """.trimIndent())
    }

    private fun logSlowPerformance(
        request: HttpServletRequest,
        response: HttpServletResponse,
        correlationInfo: String,
        metrics: PerformanceMetrics
    ) {
        logger.warn("""
            🐌 Slow Request Detected
            $correlationInfo
            Method: ${request.method}
            URI: ${request.requestURI}
            Total-Duration: ${metrics.totalDuration}ms
            Status: ${response.status}
            Memory-Used: ${metrics.memoryUsed}KB
            Memory-Peak: ${metrics.peakMemoryUsed}KB
            GC-Collections: ${metrics.gcCollections}
            Thread: ${Thread.currentThread().name}
            Active-Threads: ${Thread.activeCount()}
        """.trimIndent())
    }

    private fun logVerySlowPerformance(
        request: HttpServletRequest,
        response: HttpServletResponse,
        correlationInfo: String,
        metrics: PerformanceMetrics
    ) {
        logger.error("""
            🚨 Very Slow Request Alert
            $correlationInfo
            Method: ${request.method}
            URI: ${request.requestURI}
            Total-Duration: ${metrics.totalDuration}ms
            Status: ${response.status}
            Memory-Used: ${metrics.memoryUsed}KB
            Memory-Peak: ${metrics.peakMemoryUsed}KB
            Memory-Free: ${metrics.freeMemory}KB
            GC-Collections: ${metrics.gcCollections}
            Thread: ${Thread.currentThread().name}
            Active-Threads: ${Thread.activeCount()}
            Parameters: ${getParameterSummary(request)}
            User-Agent: ${request.getHeader("User-Agent") ?: "unknown"}
        """.trimIndent())
    }

    private fun getPerformanceSeverity(duration: Long): PerformanceSeverity {
        return when {
            duration >= VERY_SLOW_REQUEST_THRESHOLD -> PerformanceSeverity.VERY_SLOW
            duration >= SLOW_REQUEST_THRESHOLD -> PerformanceSeverity.SLOW
            else -> PerformanceSeverity.NORMAL
        }
    }

    private fun getParameterSummary(request: HttpServletRequest): String {
        return if (request.parameterMap.isEmpty()) {
            "none"
        } else {
            "${request.parameterMap.size} parameters"
        }
    }

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val uri = request.requestURI
        // Skip performance logging for static resources but include API endpoints
        return uri.startsWith("/css/") ||
                uri.startsWith("/js/") ||
                uri.startsWith("/images/") ||
                uri.endsWith(".ico")
    }

    private enum class PerformanceSeverity {
        NORMAL, SLOW, VERY_SLOW
    }
}

/**
 * Performance metrics collection helper
 */
private class PerformanceMetrics private constructor(
    private val startTime: Long,
    private val startMemory: Long,
    private val runtime: Runtime
) {
    companion object {
        fun start(): PerformanceMetrics {
            val runtime = Runtime.getRuntime()
            System.gc() // Suggest garbage collection for more accurate memory measurement
            return PerformanceMetrics(
                startTime = System.currentTimeMillis(),
                startMemory = runtime.totalMemory() - runtime.freeMemory(),
                runtime = runtime
            )
        }
    }

    fun finish(): PerformanceMetrics {
        return this
    }

    val totalDuration: Long
        get() = System.currentTimeMillis() - startTime

    val memoryUsed: Long
        get() = (runtime.totalMemory() - runtime.freeMemory() - startMemory) / 1024

    val peakMemoryUsed: Long
        get() = runtime.totalMemory() / 1024

    val freeMemory: Long
        get() = runtime.freeMemory() / 1024

    val gcCollections: Int
        get() = java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()
            .sumOf { it.collectionCount }.toInt()
}