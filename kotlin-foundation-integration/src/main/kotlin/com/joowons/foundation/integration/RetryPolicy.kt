package com.joowons.foundation.integration

import java.time.Duration
import kotlin.math.pow

interface RetryPolicy {
    fun shouldRetry(attempt: Int, exception: Throwable): Boolean
    fun getDelay(attempt: Int): Duration
}

class ExponentialBackoffRetryPolicy(
    private val maxAttempts: Int = 3,
    private val baseDelay: Duration = Duration.ofMillis(100),
    private val maxDelay: Duration = Duration.ofSeconds(5),
    private val retryableExceptions: Set<Class<out Throwable>> = setOf(RuntimeException::class.java)
) : RetryPolicy {

    override fun shouldRetry(attempt: Int, exception: Throwable): Boolean {
        return attempt < maxAttempts && retryableExceptions.any { it.isAssignableFrom(exception::class.java) }
    }

    override fun getDelay(attempt: Int): Duration {
        val delay = baseDelay.toMillis() * 2.0.pow(attempt.toDouble()).toLong()
        return Duration.ofMillis(minOf(delay, maxDelay.toMillis()))
    }
}

class FixedDelayRetryPolicy(
    private val maxAttempts: Int = 3,
    private val delay: Duration = Duration.ofMillis(500),
    private val retryableExceptions: Set<Class<out Throwable>> = setOf(RuntimeException::class.java)
) : RetryPolicy {

    override fun shouldRetry(attempt: Int, exception: Throwable): Boolean {
        return attempt < maxAttempts && retryableExceptions.any { it.isAssignableFrom(exception::class.java) }
    }

    override fun getDelay(attempt: Int): Duration = delay
}

class RetryExecutor(private val retryPolicy: RetryPolicy) {

    fun <T> execute(operation: () -> T): T {
        var attempt = 0
        var lastException: Throwable? = null

        while (true) {
            try {
                return operation()
            } catch (e: Throwable) {
                lastException = e

                if (!retryPolicy.shouldRetry(attempt, e)) {
                    throw e
                }

                val delay = retryPolicy.getDelay(attempt)
                if (delay.toMillis() > 0) {
                    Thread.sleep(delay.toMillis())
                }

                attempt++
            }
        }
    }
}