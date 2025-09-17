package com.joowons.foundation.data.dto

import com.joowons.foundation.architecture.dto.BaseDTO
import com.joowons.foundation.architecture.dto.DataTransferObject
import java.time.LocalDateTime

interface PersistenceDTO : DataTransferObject

interface EntityProjection : DataTransferObject

abstract class BasePersistenceDTO : BaseDTO(), PersistenceDTO

data class EntityMetadata(
    val id: String,
    val version: Long? = null,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val createdBy: String? = null,
    val updatedBy: String? = null
) : BasePersistenceDTO()

interface ProjectionDTO : DataTransferObject {
    val projectionType: String
}

abstract class BaseProjectionDTO(
    override val projectionType: String
) : BaseDTO(), ProjectionDTO

data class AuditDTO(
    val entityId: String,
    val entityType: String,
    val operation: String,
    val oldValues: Map<String, Any?>? = null,
    val newValues: Map<String, Any?>? = null,
    val performedBy: String,
    val performedAt: LocalDateTime = LocalDateTime.now()
) : BasePersistenceDTO()