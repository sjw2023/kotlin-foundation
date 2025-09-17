package com.joowons.foundation.web.validation

import com.joowons.foundation.architecture.dto.DataTransferObject
import java.util.regex.Pattern

object CommonValidators {

    fun notNull(value: Any?, fieldName: String): ValidationError? =
        if (value == null) ValidationError(fieldName, "must not be null") else null

    fun notBlank(value: String?, fieldName: String): ValidationError? =
        if (value.isNullOrBlank()) ValidationError(fieldName, "must not be blank", value) else null

    fun notEmpty(value: Collection<*>?, fieldName: String): ValidationError? =
        if (value.isNullOrEmpty()) ValidationError(fieldName, "must not be empty", value) else null

    fun minLength(value: String?, fieldName: String, min: Int): ValidationError? =
        if (value != null && value.length < min) {
            ValidationError(fieldName, "must be at least $min characters", value)
        } else null

    fun maxLength(value: String?, fieldName: String, max: Int): ValidationError? =
        if (value != null && value.length > max) {
            ValidationError(fieldName, "must be at most $max characters", value)
        } else null

    fun pattern(value: String?, fieldName: String, pattern: String): ValidationError? =
        if (value != null && !Pattern.matches(pattern, value)) {
            ValidationError(fieldName, "must match pattern: $pattern", value)
        } else null

    fun email(value: String?, fieldName: String): ValidationError? {
        val emailPattern = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$"
        return pattern(value, fieldName, emailPattern)?.copy(message = "must be a valid email address")
    }

    fun min(value: Number?, fieldName: String, min: Number): ValidationError? =
        if (value != null && value.toDouble() < min.toDouble()) {
            ValidationError(fieldName, "must be at least $min", value)
        } else null

    fun max(value: Number?, fieldName: String, max: Number): ValidationError? =
        if (value != null && value.toDouble() > max.toDouble()) {
            ValidationError(fieldName, "must be at most $max", value)
        } else null

    fun positive(value: Number?, fieldName: String): ValidationError? =
        if (value != null && value.toDouble() <= 0) {
            ValidationError(fieldName, "must be positive", value)
        } else null

    fun positiveOrZero(value: Number?, fieldName: String): ValidationError? =
        if (value != null && value.toDouble() < 0) {
            ValidationError(fieldName, "must be positive or zero", value)
        } else null
}

class ValidationBuilder<T : DataTransferObject>(private val dto: T) {
    private val errors = mutableListOf<ValidationError>()

    fun field(fieldName: String, value: Any?): FieldValidator {
        return FieldValidator(fieldName, value, errors)
    }

    fun build(): ValidationResult {
        return if (errors.isEmpty()) {
            ValidationResult.valid()
        } else {
            ValidationResult.invalid(errors)
        }
    }
}

class FieldValidator(
    private val fieldName: String,
    private val value: Any?,
    private val errors: MutableList<ValidationError>
) {

    fun notNull(): FieldValidator {
        CommonValidators.notNull(value, fieldName)?.let { errors.add(it) }
        return this
    }

    fun notBlank(): FieldValidator {
        CommonValidators.notBlank(value as? String, fieldName)?.let { errors.add(it) }
        return this
    }

    fun notEmpty(): FieldValidator {
        CommonValidators.notEmpty(value as? Collection<*>, fieldName)?.let { errors.add(it) }
        return this
    }

    fun minLength(min: Int): FieldValidator {
        CommonValidators.minLength(value as? String, fieldName, min)?.let { errors.add(it) }
        return this
    }

    fun maxLength(max: Int): FieldValidator {
        CommonValidators.maxLength(value as? String, fieldName, max)?.let { errors.add(it) }
        return this
    }

    fun pattern(pattern: String): FieldValidator {
        CommonValidators.pattern(value as? String, fieldName, pattern)?.let { errors.add(it) }
        return this
    }

    fun email(): FieldValidator {
        CommonValidators.email(value as? String, fieldName)?.let { errors.add(it) }
        return this
    }

    fun min(min: Number): FieldValidator {
        CommonValidators.min(value as? Number, fieldName, min)?.let { errors.add(it) }
        return this
    }

    fun max(max: Number): FieldValidator {
        CommonValidators.max(value as? Number, fieldName, max)?.let { errors.add(it) }
        return this
    }

    fun positive(): FieldValidator {
        CommonValidators.positive(value as? Number, fieldName)?.let { errors.add(it) }
        return this
    }

    fun positiveOrZero(): FieldValidator {
        CommonValidators.positiveOrZero(value as? Number, fieldName)?.let { errors.add(it) }
        return this
    }

    fun custom(validator: (Any?) -> String?): FieldValidator {
        validator(value)?.let { message ->
            errors.add(ValidationError(fieldName, message, value))
        }
        return this
    }
}

fun <T : DataTransferObject> T.validate(block: ValidationBuilder<T>.() -> Unit): ValidationResult {
    val builder = ValidationBuilder(this)
    builder.block()
    return builder.build()
}