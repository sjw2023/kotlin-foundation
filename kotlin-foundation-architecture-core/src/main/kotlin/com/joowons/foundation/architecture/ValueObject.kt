package com.joowons.foundation.architecture

abstract class ValueObject {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (this::class != other?.let { it::class }) return false
        return equalityComponents() == (other as ValueObject).equalityComponents()
    }

    override fun hashCode(): Int = equalityComponents().hashCode()

    protected abstract fun equalityComponents(): List<Any?>

    override fun toString(): String {
        val components = equalityComponents().joinToString(", ")
        return "${this::class.simpleName}($components)"
    }
}