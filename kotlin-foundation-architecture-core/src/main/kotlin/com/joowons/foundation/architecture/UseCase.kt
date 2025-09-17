package com.joowons.foundation.architecture

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class UseCase

interface UseCaseMarker<Request, Response> {
    fun execute(request: Request): Response
}