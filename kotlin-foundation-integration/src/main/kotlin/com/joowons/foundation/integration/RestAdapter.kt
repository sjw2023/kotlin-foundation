package com.joowons.foundation.integration

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono

abstract class RestAdapter<Request, Response>(
    protected val webClient: WebClient,
    protected val baseUrl: String
) : ExternalServiceGateway<Request, Response> {

    override fun call(request: Request): Response {
        return callAsync(request).get()
    }

    override fun callAsync(request: Request): java.util.concurrent.CompletableFuture<Response> {
        val mono = performRequest(request)
        return mono.toFuture()
    }

    protected abstract fun performRequest(request: Request): Mono<Response>

    protected fun get(path: String) =
        webClient.get().uri("$baseUrl$path")

    protected fun post(path: String) =
        webClient.post().uri("$baseUrl$path")

    protected fun put(path: String) =
        webClient.put().uri("$baseUrl$path")

    protected fun delete(path: String) =
        webClient.delete().uri("$baseUrl$path")

    protected fun withHeaders(headers: Map<String, String>): (WebClient.RequestHeadersSpec<*>) -> WebClient.RequestHeadersSpec<*> =
        { spec ->
            headers.forEach { (key, value) -> spec.header(key, value) }
            spec
        }

    protected fun withBearerToken(token: String): (WebClient.RequestHeadersSpec<*>) -> WebClient.RequestHeadersSpec<*> =
        { spec -> spec.header(HttpHeaders.AUTHORIZATION, "Bearer $token") }
}