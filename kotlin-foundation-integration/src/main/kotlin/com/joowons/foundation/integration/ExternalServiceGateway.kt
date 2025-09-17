package com.joowons.foundation.integration

interface ExternalServiceGateway<Request, Response> {
    fun call(request: Request): Response
    fun callAsync(request: Request): java.util.concurrent.CompletableFuture<Response>
}

abstract class BaseExternalServiceGateway<Request, Response> : ExternalServiceGateway<Request, Response> {

    override fun callAsync(request: Request): java.util.concurrent.CompletableFuture<Response> {
        return java.util.concurrent.CompletableFuture.supplyAsync { call(request) }
    }

    protected fun <T> handleFailure(operation: () -> T, fallback: (() -> T)? = null): T {
        return try {
            operation()
        } catch (e: Exception) {
            if (fallback != null) {
                fallback()
            } else {
                throw ExternalServiceException("External service call failed", e)
            }
        }
    }
}

class ExternalServiceException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)