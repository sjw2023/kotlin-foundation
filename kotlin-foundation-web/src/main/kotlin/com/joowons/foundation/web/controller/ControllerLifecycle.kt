package com.joowons.foundation.web.controller

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class PreProcess(
    val description: String = ""
)

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class PostProcess(
    val description: String = ""
)

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class OnError(
    val exceptions: Array<kotlin.reflect.KClass<out Throwable>> = []
)

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class ValidateRequest(
    val groups: Array<kotlin.reflect.KClass<*>> = []
)

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class TransformResponse(
    val transformer: String = ""
)

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Cached(
    val ttl: Long = 300, // seconds
    val key: String = ""
)

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RateLimited(
    val requests: Int = 100,
    val windowSeconds: Long = 60
)

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Secured(
    val roles: Array<String> = [],
    val permissions: Array<String> = []
)

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Audited(
    val action: String = "",
    val includeRequestBody: Boolean = false,
    val includeResponseBody: Boolean = false
)

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Traced(
    val operationName: String = ""
)

interface ControllerInterceptor {
    fun preProcess(context: ControllerContext): Boolean
    fun postProcess(context: ControllerContext, result: Any?)
    fun onError(context: ControllerContext, exception: Throwable)
}

data class ControllerContext(
    val controllerClass: Class<*>,
    val methodName: String,
    val arguments: Array<Any?>,
    val httpMethod: String,
    val requestPath: String,
    val headers: Map<String, String> = emptyMap(),
    val startTime: Long = System.currentTimeMillis()
) {
    fun getExecutionTime(): Long = System.currentTimeMillis() - startTime
}