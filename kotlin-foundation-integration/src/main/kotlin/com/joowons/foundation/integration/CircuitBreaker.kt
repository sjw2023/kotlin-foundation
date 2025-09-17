package com.joowons.foundation.integration

import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

enum class CircuitBreakerState {
    CLOSED, OPEN, HALF_OPEN
}

class CircuitBreaker(
    private val failureThreshold: Int = 5,
    private val recoveryTimeout: Duration = Duration.ofMinutes(1),
    private val successThreshold: Int = 3
) {
    private val failureCount = AtomicInteger(0)
    private val successCount = AtomicInteger(0)
    private val state = AtomicReference(CircuitBreakerState.CLOSED)
    private val lastFailureTime = AtomicReference<LocalDateTime>()

    fun <T> execute(operation: () -> T): T {
        when (state.get()) {
            CircuitBreakerState.OPEN -> {
                if (shouldAttemptReset()) {
                    state.set(CircuitBreakerState.HALF_OPEN)
                } else {
                    throw CircuitBreakerOpenException("Circuit breaker is OPEN")
                }
            }
            CircuitBreakerState.HALF_OPEN -> {
                // Allow limited calls to test if service is recovered
            }
            CircuitBreakerState.CLOSED -> {
                // Normal operation
            }
        }

        return try {
            val result = operation()
            onSuccess()
            result
        } catch (e: Exception) {
            onFailure()
            throw e
        }
    }

    private fun shouldAttemptReset(): Boolean {
        val lastFailure = lastFailureTime.get() ?: return false
        return LocalDateTime.now().isAfter(lastFailure.plus(recoveryTimeout))
    }

    private fun onSuccess() {
        when (state.get()) {
            CircuitBreakerState.HALF_OPEN -> {
                val count = successCount.incrementAndGet()
                if (count >= successThreshold) {
                    reset()
                }
            }
            CircuitBreakerState.CLOSED -> {
                failureCount.set(0)
            }
            CircuitBreakerState.OPEN -> {
                // Should not happen
            }
        }
    }

    private fun onFailure() {
        lastFailureTime.set(LocalDateTime.now())

        when (state.get()) {
            CircuitBreakerState.CLOSED -> {
                val count = failureCount.incrementAndGet()
                if (count >= failureThreshold) {
                    state.set(CircuitBreakerState.OPEN)
                }
            }
            CircuitBreakerState.HALF_OPEN -> {
                state.set(CircuitBreakerState.OPEN)
                successCount.set(0)
            }
            CircuitBreakerState.OPEN -> {
                // Already open, do nothing
            }
        }
    }

    private fun reset() {
        failureCount.set(0)
        successCount.set(0)
        state.set(CircuitBreakerState.CLOSED)
    }

    fun getState(): CircuitBreakerState = state.get()
}

class CircuitBreakerOpenException(message: String) : RuntimeException(message)