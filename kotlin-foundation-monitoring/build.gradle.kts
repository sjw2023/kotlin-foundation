dependencies {
    // Core modules
    api(project(":kotlin-foundation-architecture-core"))

    // Spring AOP for monitoring annotations
    api("org.springframework.boot:spring-boot-starter-aop")
    api("org.springframework.boot:spring-boot-starter-actuator")

    // Spring Web for filter support
    api("org.springframework.boot:spring-boot-starter-web")

    // Micrometer for metrics
    api("io.micrometer:micrometer-core")

    // Optional tracing
    compileOnly("io.micrometer:micrometer-tracing")
}