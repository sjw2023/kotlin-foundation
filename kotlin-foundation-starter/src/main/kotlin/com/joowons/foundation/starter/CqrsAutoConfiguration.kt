package com.joowons.foundation.starter

import com.joowons.foundation.cqrs.*
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@ConditionalOnProperty(
    prefix = "joowons.foundation.cqrs",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true
)
class CqrsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    fun commandBus(applicationContext: ApplicationContext): CommandBus {
        val handlers = applicationContext.getBeansOfType(CommandHandlerMarker::class.java)
            .values
            .associate { handler ->
                val handlerClass = handler::class.java
                val commandType = findCommandType(handlerClass)
                @Suppress("UNCHECKED_CAST")
                commandType to handler as CommandHandlerMarker<Command, Any>
            }
        return SimpleCommandBus(handlers)
    }

    @Bean
    @ConditionalOnMissingBean
    fun queryBus(applicationContext: ApplicationContext): QueryBus {
        val handlers = applicationContext.getBeansOfType(QueryHandlerMarker::class.java)
            .values
            .associate { handler ->
                val handlerClass = handler::class.java
                val queryType = findQueryType(handlerClass)
                @Suppress("UNCHECKED_CAST")
                queryType to handler as QueryHandlerMarker<Query<Any>, Any>
            }
        return SimpleQueryBus(handlers)
    }

    @Bean
    @ConditionalOnMissingBean
    fun eventBus(applicationContext: ApplicationContext): EventBus {
        val handlers = applicationContext.getBeansOfType(EventHandler::class.java)
            .values
            .groupBy { handler ->
                findEventType(handler::class.java)
            }
            .mapValues { (_, handlers) ->
                @Suppress("UNCHECKED_CAST")
                handlers as List<EventHandler<com.joowons.foundation.architecture.DomainEvent>>
            }
        return SimpleEventBus(handlers)
    }

    private fun findCommandType(handlerClass: Class<*>): Class<out Command> {
        val interfaces = handlerClass.genericInterfaces
        interfaces.forEach { interfaceType ->
            if (interfaceType is java.lang.reflect.ParameterizedType &&
                interfaceType.rawType == CommandHandlerMarker::class.java) {
                @Suppress("UNCHECKED_CAST")
                return interfaceType.actualTypeArguments[0] as Class<out Command>
            }
        }
        throw IllegalArgumentException("Could not determine command type for handler: ${handlerClass.simpleName}")
    }

    private fun findQueryType(handlerClass: Class<*>): Class<out Query<*>> {
        val interfaces = handlerClass.genericInterfaces
        interfaces.forEach { interfaceType ->
            if (interfaceType is java.lang.reflect.ParameterizedType &&
                interfaceType.rawType == QueryHandlerMarker::class.java) {
                @Suppress("UNCHECKED_CAST")
                return interfaceType.actualTypeArguments[0] as Class<out Query<*>>
            }
        }
        throw IllegalArgumentException("Could not determine query type for handler: ${handlerClass.simpleName}")
    }

    private fun findEventType(handlerClass: Class<*>): Class<out com.joowons.foundation.architecture.DomainEvent> {
        val interfaces = handlerClass.genericInterfaces
        interfaces.forEach { interfaceType ->
            if (interfaceType is java.lang.reflect.ParameterizedType &&
                interfaceType.rawType == EventHandler::class.java) {
                @Suppress("UNCHECKED_CAST")
                return interfaceType.actualTypeArguments[0] as Class<out com.joowons.foundation.architecture.DomainEvent>
            }
        }
        throw IllegalArgumentException("Could not determine event type for handler: ${handlerClass.simpleName}")
    }
}