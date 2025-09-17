dependencies {
    // All foundation modules
    api(project(":kotlin-foundation-architecture-core"))
    api(project(":kotlin-foundation-cqrs"))
    api(project(":kotlin-foundation-web"))
    api(project(":kotlin-foundation-data"))
    api(project(":kotlin-foundation-service"))
    api(project(":kotlin-foundation-integration"))
    api(project(":kotlin-foundation-monitoring"))

    // Spring Boot Configuration Processor
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
}