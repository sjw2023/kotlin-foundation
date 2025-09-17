package com.joowons.foundation.monitoring

data class HealthStatus(
    val status: String,
    val details: Map<String, Any> = emptyMap()
) {
    companion object {
        fun up(details: Map<String, Any> = emptyMap()) = HealthStatus("UP", details)
        fun down(details: Map<String, Any> = emptyMap()) = HealthStatus("DOWN", details)
    }
}

interface HealthCheck {
    fun checkHealth(): HealthStatus
}

abstract class BaseHealthCheck(
    private val name: String
) : HealthCheck {

    override fun checkHealth(): HealthStatus {
        return try {
            val isHealthy = performHealthCheck()
            if (isHealthy) {
                HealthStatus.up(mapOf(
                    "service" to name,
                    "status" to "healthy"
                ))
            } else {
                HealthStatus.down(mapOf(
                    "service" to name,
                    "status" to "unhealthy",
                    "reason" to getUnhealthyReason()
                ))
            }
        } catch (e: Exception) {
            HealthStatus.down(mapOf(
                "service" to name,
                "status" to "error",
                "error" to (e.message ?: "Unknown error")
            ))
        }
    }

    protected abstract fun performHealthCheck(): Boolean

    protected open fun getUnhealthyReason(): String = "Health check failed"
}