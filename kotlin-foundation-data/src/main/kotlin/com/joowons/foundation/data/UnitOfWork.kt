package com.joowons.foundation.data

import org.springframework.transaction.annotation.Transactional

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Transactional
annotation class UnitOfWork(
    val readOnly: Boolean = false
)

interface UnitOfWorkManager {
    fun <T> executeInTransaction(operation: () -> T): T
    fun <T> executeInReadOnlyTransaction(operation: () -> T): T
}