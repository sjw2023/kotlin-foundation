package com.joowons.foundation.architecture.dto

import java.time.LocalDateTime

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class DTO

interface DataTransferObject

abstract class BaseDTO : DataTransferObject {
    open val timestamp: LocalDateTime = LocalDateTime.now()
}

interface RequestDTO : DataTransferObject

interface ResponseDTO : DataTransferObject

interface CommandDTO : RequestDTO

interface QueryDTO : RequestDTO

abstract class BaseRequestDTO : BaseDTO(), RequestDTO

abstract class BaseResponseDTO : BaseDTO(), ResponseDTO

abstract class BaseCommandDTO : BaseRequestDTO(), CommandDTO

abstract class BaseQueryDTO : BaseRequestDTO(), QueryDTO