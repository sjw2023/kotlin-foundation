package com.joowons.foundation.service

import com.joowons.foundation.architecture.UseCaseMarker
import com.joowons.foundation.data.UnitOfWork

@UnitOfWork
abstract class TransactionalUseCase<Request, Response> : UseCaseMarker<Request, Response> {

    abstract override fun execute(request: Request): Response

    protected fun executeInTransaction(operation: () -> Response): Response {
        return operation()
    }
}

@UnitOfWork(readOnly = true)
abstract class ReadOnlyUseCase<Request, Response> : UseCaseMarker<Request, Response> {

    abstract override fun execute(request: Request): Response
}