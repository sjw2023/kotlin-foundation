package com.joowons.foundation.architecture.dto

interface DTOMapper<Entity, DTO> {
    fun toDTO(entity: Entity): DTO
    fun toEntity(dto: DTO): Entity
    fun toDTOs(entities: List<Entity>): List<DTO> = entities.map { toDTO(it) }
    fun toEntities(dtos: List<DTO>): List<Entity> = dtos.map { toEntity(it) }
}

interface RequestMapper<Entity, RequestDTO> {
    fun toEntity(dto: RequestDTO): Entity
    fun toEntities(dtos: List<RequestDTO>): List<Entity> = dtos.map { toEntity(it) }
}

interface ResponseMapper<Entity, ResponseDTO> {
    fun toDTO(entity: Entity): ResponseDTO
    fun toDTOs(entities: List<Entity>): List<ResponseDTO> = entities.map { toDTO(it) }
}

abstract class BaseDTOMapper<Entity, RequestDTO, ResponseDTO> :
    RequestMapper<Entity, RequestDTO>,
    ResponseMapper<Entity, ResponseDTO> {

    fun toCreateEntity(dto: RequestDTO): Entity = toEntity(dto)

    abstract fun toUpdateEntity(existing: Entity, dto: RequestDTO): Entity
}

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Mapper(val value: String = "")