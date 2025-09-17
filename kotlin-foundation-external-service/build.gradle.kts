dependencies {
    // Core modules
    api(project(":kotlin-foundation-architecture-core"))

    // Spring for HTTP client and configuration
    api("org.springframework.boot:spring-boot-starter-web")
    api("org.springframework.boot:spring-boot-starter-cache")

    // JSON processing
    api("com.fasterxml.jackson.core:jackson-databind")
    api("com.fasterxml.jackson.module:jackson-module-kotlin")

    // HTTP client
    api("org.springframework.boot:spring-boot-starter-webflux")

    // Caching
    api("org.springframework.boot:spring-boot-starter-data-redis")
    compileOnly("org.springframework.boot:spring-boot-starter-data-jpa")
}