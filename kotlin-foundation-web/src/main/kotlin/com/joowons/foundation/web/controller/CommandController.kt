package com.joowons.foundation.web.controller

import com.joowons.foundation.architecture.dto.CommandDTO
import com.joowons.foundation.architecture.dto.CreateValidation
import com.joowons.foundation.cqrs.Command
import com.joowons.foundation.cqrs.CommandBus
import com.joowons.foundation.web.StandardApiResponse
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody

abstract class CommandController(
    protected val commandBus: CommandBus
) : AbstractController() {

    protected inline fun <reified T : Command, R> executeCommand(
        @RequestBody @Validated(CreateValidation::class) commandDto: CommandDTO,
        crossinline mapper: (CommandDTO) -> T
    ): ResponseEntity<StandardApiResponse<R>> {
        return try {
            val command = mapper(commandDto)
            val result = commandBus.send<R>(command)
            created(result)
        } catch (e: Exception) {
            handleCommandError(e)
        }
    }

    protected fun <R> handleCommandError(exception: Exception): ResponseEntity<StandardApiResponse<R>> {
        return when (exception) {
            is IllegalArgumentException -> badRequest(exception.message ?: "Invalid command")
            is IllegalStateException -> conflict(exception.message ?: "Command cannot be executed")
            else -> internalServerError("Command execution failed: ${exception.message}")
        }
    }
}

abstract class AsyncCommandController(
    protected val commandBus: CommandBus
) : AbstractController() {

    @PostMapping("/async")
    protected fun <T : Command> submitAsyncCommand(
        @RequestBody @Validated(CreateValidation::class) command: T
    ): ResponseEntity<StandardApiResponse<String>> {
        return try {
            // Submit command asynchronously - implementation depends on async setup
            val commandId = command.commandId
            // commandBus.sendAsync(command) - if async support is available
            accepted("Command submitted with ID: $commandId")
        } catch (e: Exception) {
            handleCommandError<String>(e)
        }
    }

    protected fun <R> handleCommandError(exception: Exception): ResponseEntity<StandardApiResponse<R>> {
        return when (exception) {
            is IllegalArgumentException -> badRequest(exception.message ?: "Invalid command")
            is IllegalStateException -> conflict(exception.message ?: "Command cannot be executed")
            else -> internalServerError("Command execution failed: ${exception.message}")
        }
    }
}