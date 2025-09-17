dependencies {
    // Core modules
    api(project(":kotlin-foundation-architecture-core"))

    // Web client for REST integrations
    api("org.springframework.boot:spring-boot-starter-webflux")

    // Optional message queue support
    compileOnly("org.springframework.boot:spring-boot-starter-amqp")
}