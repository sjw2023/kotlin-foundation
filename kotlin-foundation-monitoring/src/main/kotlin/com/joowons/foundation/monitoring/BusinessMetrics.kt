package com.joowons.foundation.monitoring

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import org.springframework.stereotype.Component

@Component
class BusinessMetrics(private val meterRegistry: MeterRegistry) {

    fun incrementCounter(name: String, vararg tags: String) {
        Counter.builder(name)
            .tags(*tags)
            .register(meterRegistry)
            .increment()
    }

    fun incrementCounter(name: String, amount: Double, vararg tags: String) {
        Counter.builder(name)
            .tags(*tags)
            .register(meterRegistry)
            .increment(amount)
    }

    fun recordTime(name: String, timeInMillis: Long, vararg tags: String) {
        Timer.builder(name)
            .tags(*tags)
            .register(meterRegistry)
            .record(timeInMillis, java.util.concurrent.TimeUnit.MILLISECONDS)
    }

    fun <T> timeOperation(name: String, operation: () -> T, vararg tags: String): T {
        return Timer.builder(name)
            .tags(*tags)
            .register(meterRegistry)
            .recordCallable(operation)!!
    }

    fun recordGauge(name: String, value: Number, vararg tags: String) {
        // Simple gauge registration - for complex use cases extend this class
        meterRegistry.gauge(name, io.micrometer.core.instrument.Tags.of(*tags), value.toDouble())
    }
}

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class BusinessMetric(
    val name: String,
    val type: MetricType = MetricType.COUNTER,
    val tags: Array<String> = []
)

enum class MetricType {
    COUNTER, TIMER, GAUGE
}