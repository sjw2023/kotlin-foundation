package com.joowons.foundation.architecture.dto

import java.time.LocalDateTime
import kotlin.reflect.KClass
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor

object MappingUtils {

    inline fun <reified T : Any> copyProperties(source: Any, target: KClass<T>): T {
        val constructor = target.primaryConstructor
            ?: throw IllegalArgumentException("Target class must have a primary constructor")

        val sourceProperties = source::class.memberProperties.associateBy { it.name }
        val constructorArgs = constructor.parameters.associateWith { param ->
            val sourceProp = sourceProperties[param.name]
            if (sourceProp != null) {
                sourceProp.getter.call(source)
            } else if (param.isOptional) {
                null
            } else {
                throw IllegalArgumentException("Required parameter '${param.name}' not found in source")
            }
        }

        return constructor.callBy(constructorArgs)
    }

    fun <T> T?.orDefault(default: T): T = this ?: default

    fun String?.orEmpty(): String = this ?: ""

    fun <T> List<T>?.orEmpty(): List<T> = this ?: emptyList()

    fun <K, V> Map<K, V>?.orEmpty(): Map<K, V> = this ?: emptyMap()

    fun LocalDateTime?.orNow(): LocalDateTime = this ?: LocalDateTime.now()
}

inline fun <reified Target : Any> Any.mapTo(): Target {
    return MappingUtils.copyProperties(this, Target::class)
}

inline fun <Source, Target> List<Source>.mapTo(mapper: (Source) -> Target): List<Target> {
    return this.map(mapper)
}

inline fun <Source, Target> List<Source>?.mapToOrEmpty(mapper: (Source) -> Target): List<Target> {
    return this?.map(mapper).orEmpty()
}