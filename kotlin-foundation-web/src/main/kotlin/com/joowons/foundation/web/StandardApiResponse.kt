package com.joowons.foundation.web

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDateTime

@JsonInclude(JsonInclude.Include.NON_NULL)
data class StandardApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null,
    val errors: List<String>? = null,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val path: String? = null
) {
    companion object {
        fun <T> success(data: T, message: String? = null): StandardApiResponse<T> =
            StandardApiResponse(success = true, data = data, message = message)

        fun <T> success(message: String? = null): StandardApiResponse<T> =
            StandardApiResponse(success = true, message = message)

        fun <T> error(message: String, errors: List<String>? = null, path: String? = null): StandardApiResponse<T> =
            StandardApiResponse(success = false, message = message, errors = errors, path = path)

        fun <T> error(errors: List<String>, path: String? = null): StandardApiResponse<T> =
            StandardApiResponse(success = false, errors = errors, path = path)
    }
}