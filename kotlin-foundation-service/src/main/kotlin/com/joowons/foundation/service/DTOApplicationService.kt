package com.joowons.foundation.service

import com.joowons.foundation.architecture.dto.*

abstract class DTOApplicationService<Request : RequestDTO, Response : ResponseDTO> :
    BaseApplicationService<Request, Response>() {

    abstract override fun execute(request: Request): Response
}

abstract class BatchDTOApplicationService<Request : RequestDTO, Response : ResponseDTO> :
    BaseApplicationService<List<Request>, List<Response>>() {

    override fun execute(request: List<Request>): List<Response> {
        validateBatch(request)
        return processBatch(request)
    }

    protected abstract fun processBatch(requests: List<Request>): List<Response>

    protected open fun validateBatch(requests: List<Request>) {
        if (requests.isEmpty()) {
            throw IllegalArgumentException("Batch cannot be empty")
        }
        if (requests.size > maxBatchSize()) {
            throw IllegalArgumentException("Batch size ${requests.size} exceeds maximum ${maxBatchSize()}")
        }
    }

    protected open fun maxBatchSize(): Int = 100
}