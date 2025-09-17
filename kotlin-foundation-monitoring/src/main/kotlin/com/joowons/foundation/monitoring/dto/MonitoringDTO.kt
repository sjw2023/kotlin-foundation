package com.joowons.foundation.monitoring.dto

import com.joowons.foundation.architecture.dto.BaseDTO
import com.joowons.foundation.architecture.dto.DataTransferObject
import java.time.LocalDateTime

interface MonitoringDTO : DataTransferObject

abstract class BaseMonitoringDTO : BaseDTO(), MonitoringDTO

data class MetricDTO(
    val name: String,
    val value: Double,
    val tags: Map<String, String> = emptyMap(),
    val unit: String? = null,
    val description: String? = null
) : BaseMonitoringDTO()

data class PerformanceDTO(
    val operation: String,
    val duration: Long, // milliseconds
    val success: Boolean,
    val errorMessage: String? = null,
    val tags: Map<String, String> = emptyMap()
) : BaseMonitoringDTO()

data class AuditLogDTO(
    val action: String,
    val resource: String,
    val resourceId: String?,
    val userId: String?,
    val ipAddress: String?,
    val userAgent: String?,
    val requestData: Map<String, Any?>? = null,
    val responseData: Map<String, Any?>? = null,
    val success: Boolean,
    val errorMessage: String? = null
) : BaseMonitoringDTO()

data class HealthCheckDTO(
    val name: String,
    val status: String, // UP, DOWN, UNKNOWN
    val details: Map<String, Any> = emptyMap(),
    val duration: Long? = null // milliseconds
) : BaseMonitoringDTO()

data class AlertDTO(
    val alertId: String,
    val severity: String, // CRITICAL, WARNING, INFO
    val title: String,
    val description: String,
    val source: String,
    val tags: Map<String, String> = emptyMap(),
    val resolved: Boolean = false,
    val resolvedAt: LocalDateTime? = null
) : BaseMonitoringDTO()

data class TraceDTO(
    val traceId: String,
    val spanId: String,
    val parentSpanId: String? = null,
    val operation: String,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime? = null,
    val duration: Long? = null,
    val tags: Map<String, String> = emptyMap(),
    val logs: List<String> = emptyList(),
    val errors: List<String> = emptyList()
) : BaseMonitoringDTO()