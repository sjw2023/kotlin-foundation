package com.joowons.foundation.service

import com.joowons.foundation.architecture.UseCaseMarker

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationService

abstract class BaseApplicationService<Request, Response> : UseCaseMarker<Request, Response> {

    abstract override fun execute(request: Request): Response

    protected fun <T> validate(condition: Boolean, message: String): T {
        if (!condition) {
            throw IllegalArgumentException(message)
        }
        @Suppress("UNCHECKED_CAST")
        return Unit as T
    }

    protected fun validateNotNull(value: Any?, fieldName: String) {
        if (value == null) {
            throw IllegalArgumentException("$fieldName cannot be null")
        }
    }

    protected fun validateNotBlank(value: String?, fieldName: String) {
        if (value.isNullOrBlank()) {
            throw IllegalArgumentException("$fieldName cannot be blank")
        }
    }
}