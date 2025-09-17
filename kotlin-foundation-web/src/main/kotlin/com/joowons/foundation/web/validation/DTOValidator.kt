package com.joowons.foundation.web.validation

import com.joowons.foundation.architecture.dto.DataTransferObject

interface DTOValidator<T : DataTransferObject> {
    fun validate(dto: T): ValidationResult
    fun validateAndThrow(dto: T) {
        val result = validate(dto)
        if (!result.isValid) {
            throw DTOValidationException(result.errors)
        }
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val errors: List<ValidationError> = emptyList()
) {
    companion object {
        fun valid(): ValidationResult = ValidationResult(true)
        fun invalid(errors: List<ValidationError>): ValidationResult = ValidationResult(false, errors)
        fun invalid(error: ValidationError): ValidationResult = ValidationResult(false, listOf(error))
        fun invalid(field: String, message: String): ValidationResult =
            ValidationResult(false, listOf(ValidationError(field, message)))
    }
}

data class ValidationError(
    val field: String,
    val message: String,
    val rejectedValue: Any? = null
)

class DTOValidationException(
    val errors: List<ValidationError>
) : RuntimeException("DTO validation failed: ${errors.joinToString(", ") { "${it.field}: ${it.message}" }}")

abstract class CompositeValidator<T : DataTransferObject> : DTOValidator<T> {

    protected abstract fun getValidators(): List<DTOValidator<T>>

    override fun validate(dto: T): ValidationResult {
        val allErrors = mutableListOf<ValidationError>()

        getValidators().forEach { validator ->
            val result = validator.validate(dto)
            if (!result.isValid) {
                allErrors.addAll(result.errors)
            }
        }

        return if (allErrors.isEmpty()) {
            ValidationResult.valid()
        } else {
            ValidationResult.invalid(allErrors)
        }
    }
}

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ValidatedDTO(val validators: Array<String> = [])