package com.joowons.foundation.web.controller

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import jakarta.servlet.http.HttpServletRequest

@Aspect
@Component
class ControllerLifecycleAspect(
    private val interceptors: List<ControllerInterceptor> = emptyList(),
    private val httpServletRequest: HttpServletRequest? = null
) {

    private val logger = LoggerFactory.getLogger(ControllerLifecycleAspect::class.java)

    @Around("@annotation(preProcess)")
    fun handlePreProcess(joinPoint: ProceedingJoinPoint, preProcess: PreProcess): Any? {
        val context = createContext(joinPoint)

        logger.debug("PreProcess: ${preProcess.description} for ${context.methodName}")

        interceptors.forEach { interceptor ->
            if (!interceptor.preProcess(context)) {
                throw RuntimeException("PreProcess failed for ${context.methodName}")
            }
        }

        return joinPoint.proceed()
    }

    @Around("@annotation(postProcess)")
    fun handlePostProcess(joinPoint: ProceedingJoinPoint, postProcess: PostProcess): Any? {
        val context = createContext(joinPoint)

        try {
            val result = joinPoint.proceed()

            logger.debug("PostProcess: ${postProcess.description} for ${context.methodName}")

            interceptors.forEach { interceptor ->
                interceptor.postProcess(context, result)
            }

            return result
        } catch (e: Throwable) {
            interceptors.forEach { interceptor ->
                interceptor.onError(context, e)
            }
            throw e
        }
    }

    @Around("@annotation(traced)")
    fun handleTraced(joinPoint: ProceedingJoinPoint, traced: Traced): Any? {
        val context = createContext(joinPoint)
        val operationName = traced.operationName.ifEmpty { context.methodName }

        logger.info("Starting traced operation: $operationName")
        val startTime = System.currentTimeMillis()

        try {
            val result = joinPoint.proceed()
            val duration = System.currentTimeMillis() - startTime
            logger.info("Completed traced operation: $operationName in ${duration}ms")
            return result
        } catch (e: Throwable) {
            val duration = System.currentTimeMillis() - startTime
            logger.error("Failed traced operation: $operationName in ${duration}ms", e)
            throw e
        }
    }

    @Around("@annotation(audited)")
    fun handleAudited(joinPoint: ProceedingJoinPoint, audited: Audited): Any? {
        val context = createContext(joinPoint)
        val action = audited.action.ifEmpty { context.methodName }

        logger.info("Auditing action: $action by controller: ${context.controllerClass.simpleName}")

        if (audited.includeRequestBody) {
            logger.debug("Request body: ${context.arguments.contentToString()}")
        }

        try {
            val result = joinPoint.proceed()

            if (audited.includeResponseBody) {
                logger.debug("Response body: $result")
            }

            logger.info("Successfully completed audited action: $action")
            return result
        } catch (e: Throwable) {
            logger.error("Failed audited action: $action", e)
            throw e
        }
    }

    private fun createContext(joinPoint: ProceedingJoinPoint): ControllerContext {
        val method = joinPoint.signature.name
        val controllerClass = joinPoint.target::class.java
        val arguments = joinPoint.args

        val httpMethod = httpServletRequest?.method ?: "UNKNOWN"
        val requestPath = httpServletRequest?.requestURI ?: "UNKNOWN"
        val headers = httpServletRequest?.headerNames?.asSequence()?.associateWith { headerName ->
            httpServletRequest.getHeader(headerName)
        } ?: emptyMap()

        return ControllerContext(
            controllerClass = controllerClass,
            methodName = method,
            arguments = arguments,
            httpMethod = httpMethod,
            requestPath = requestPath,
            headers = headers
        )
    }
}