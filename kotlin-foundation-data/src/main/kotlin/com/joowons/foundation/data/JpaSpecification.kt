package com.joowons.foundation.data

import com.joowons.foundation.architecture.Specification
import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.CriteriaQuery
import jakarta.persistence.criteria.Predicate
import jakarta.persistence.criteria.Root
import org.springframework.data.jpa.domain.Specification as SpringSpecification

abstract class JpaSpecification<T> : Specification<T>, SpringSpecification<T> {

    override fun toPredicate(
        root: Root<T>,
        query: CriteriaQuery<*>,
        criteriaBuilder: CriteriaBuilder
    ): Predicate? = buildPredicate(root, query, criteriaBuilder)

    abstract fun buildPredicate(
        root: Root<T>,
        query: CriteriaQuery<*>,
        criteriaBuilder: CriteriaBuilder
    ): Predicate?

    override fun and(other: Specification<T>): JpaSpecification<T> {
        return object : JpaSpecification<T>() {
            override fun buildPredicate(
                root: Root<T>,
                query: CriteriaQuery<*>,
                criteriaBuilder: CriteriaBuilder
            ): Predicate? {
                val left = this@JpaSpecification.buildPredicate(root, query, criteriaBuilder)
                val right = (other as? JpaSpecification<T>)?.buildPredicate(root, query, criteriaBuilder)

                return when {
                    left != null && right != null -> criteriaBuilder.and(left, right)
                    left != null -> left
                    right != null -> right
                    else -> null
                }
            }

            override fun isSatisfiedBy(candidate: T): Boolean =
                this@JpaSpecification.isSatisfiedBy(candidate) && other.isSatisfiedBy(candidate)
        }
    }

    override fun or(other: Specification<T>): JpaSpecification<T> {
        return object : JpaSpecification<T>() {
            override fun buildPredicate(
                root: Root<T>,
                query: CriteriaQuery<*>,
                criteriaBuilder: CriteriaBuilder
            ): Predicate? {
                val left = this@JpaSpecification.buildPredicate(root, query, criteriaBuilder)
                val right = (other as? JpaSpecification<T>)?.buildPredicate(root, query, criteriaBuilder)

                return when {
                    left != null && right != null -> criteriaBuilder.or(left, right)
                    left != null -> left
                    right != null -> right
                    else -> null
                }
            }

            override fun isSatisfiedBy(candidate: T): Boolean =
                this@JpaSpecification.isSatisfiedBy(candidate) || other.isSatisfiedBy(candidate)
        }
    }

    override fun not(): JpaSpecification<T> {
        return object : JpaSpecification<T>() {
            override fun buildPredicate(
                root: Root<T>,
                query: CriteriaQuery<*>,
                criteriaBuilder: CriteriaBuilder
            ): Predicate? {
                val predicate = this@JpaSpecification.buildPredicate(root, query, criteriaBuilder)
                return predicate?.let { criteriaBuilder.not(it) }
            }

            override fun isSatisfiedBy(candidate: T): Boolean =
                !this@JpaSpecification.isSatisfiedBy(candidate)
        }
    }
}