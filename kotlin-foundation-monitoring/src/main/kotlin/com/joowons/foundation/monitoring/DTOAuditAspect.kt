package com.joowons.foundation.monitoring

import com.joowons.foundation.architecture.dto.DataTransferObject
import com.joowons.foundation.monitoring.context.RequestLoggingContext
import com.joowons.foundation.monitoring.dto.AuditLogDTO
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Aspect
@Component
class DTOAuditAspect {

    private val logger = LoggerFactory.getLogger(DTOAuditAspect::class.java)

    @Around("execution(* *..*.*(..)) && args(dto,..)")
    fun auditDTOOperation(joinPoint: ProceedingJoinPoint, dto: DataTransferObject): Any? {
        val context = RequestLoggingContext.currentOrNull()
        val correlationInfo = context?.let { "[${it.correlationId}]" } ?: "[No-Correlation]"
        val auditLog = createAuditLog(joinPoint, dto, context)

        logger.info("$correlationInfo 📝 Starting DTO operation: ${auditLog.action}")

        return try {
            val result = joinPoint.proceed()

            val successAuditLog = auditLog.copy(
                success = true,
                responseData = if (result is DataTransferObject) extractDTOData(result) else null
            )

            logger.info("$correlationInfo ✅ Completed DTO operation: ${successAuditLog.action}")
            logAuditEvent(successAuditLog)

            result
        } catch (e: Exception) {
            val failureAuditLog = auditLog.copy(
                success = false,
                errorMessage = e.message
            )

            logger.error("$correlationInfo 🚨 Failed DTO operation: ${failureAuditLog.action}", e)
            logAuditEvent(failureAuditLog)

            throw e
        }
    }

    private fun createAuditLog(joinPoint: ProceedingJoinPoint, dto: DataTransferObject, context: RequestLoggingContext?): AuditLogDTO {
        val methodName = joinPoint.signature.name
        val className = joinPoint.signature.declaringTypeName

        return AuditLogDTO(
            action = "$className.$methodName",
            resource = dto::class.simpleName ?: "Unknown",
            resourceId = extractResourceId(dto),
            userId = context?.userId ?: extractUserId(),
            ipAddress = context?.ipAddress,
            userAgent = context?.userAgent,
            requestData = extractDTOData(dto),
            success = false // Will be updated based on execution result
        )
    }

    private fun extractResourceId(dto: DataTransferObject): String? {
        return try {
            // Try to extract ID using reflection
            val idField = dto::class.java.declaredFields.find {
                it.name.equals("id", ignoreCase = true)
            }
            idField?.let {
                it.isAccessible = true
                it.get(dto)?.toString()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun extractUserId(): String? {
        // This would typically extract from Spring Security context
        // For now, return null - implement based on your security setup
        return null
    }

    private fun extractDTOData(dto: DataTransferObject): Map<String, Any?> {
        return try {
            dto::class.java.declaredFields.associate { field ->
                field.isAccessible = true
                field.name to field.get(dto)
            }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun logAuditEvent(auditLog: AuditLogDTO) {
        // This would typically send to audit logging system
        // For now, just log to application logs with correlation context
        val context = RequestLoggingContext.currentOrNull()
        val correlationInfo = context?.let { "[${it.correlationId}]" } ?: "[No-Correlation]"
        logger.info("$correlationInfo 📋 Audit: ${auditLog.action} on ${auditLog.resource} - Success: ${auditLog.success}")
    }
}