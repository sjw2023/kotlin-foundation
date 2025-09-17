package com.joowons.foundation.service

import com.joowons.foundation.architecture.Specification

interface BusinessRuleValidator<T> {
    fun validate(entity: T): ValidationResult
    fun validateWithThrow(entity: T) {
        val result = validate(entity)
        if (!result.isValid) {
            throw BusinessRuleViolationException(result.errors)
        }
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList()
) {
    companion object {
        fun valid(): ValidationResult = ValidationResult(true)
        fun invalid(errors: List<String>): ValidationResult = ValidationResult(false, errors)
        fun invalid(error: String): ValidationResult = ValidationResult(false, listOf(error))
    }
}

class BusinessRuleViolationException(
    val errors: List<String>
) : RuntimeException("Business rule violation: ${errors.joinToString(", ")}")

abstract class SpecificationBasedValidator<T> : BusinessRuleValidator<T> {

    protected abstract fun getSpecifications(): List<Pair<Specification<T>, String>>

    override fun validate(entity: T): ValidationResult {
        val errors = mutableListOf<String>()

        getSpecifications().forEach { (specification, errorMessage) ->
            if (!specification.isSatisfiedBy(entity)) {
                errors.add(errorMessage)
            }
        }

        return if (errors.isEmpty()) {
            ValidationResult.valid()
        } else {
            ValidationResult.invalid(errors)
        }
    }
}