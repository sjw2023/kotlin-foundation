dependencies {
    // Core modules
    api(project(":kotlin-foundation-architecture-core"))
    api(project(":kotlin-foundation-cqrs"))
    api(project(":kotlin-foundation-service"))

    // Spring Web
    api("org.springframework.boot:spring-boot-starter-web")
    api("org.springframework.boot:spring-boot-starter-validation")
    api("org.springframework.boot:spring-boot-starter-aop")

    // Spring Data for Page and Pageable
    api("org.springframework.data:spring-data-commons")

    // Kotlin reflection for mapping utilities
    api("org.jetbrains.kotlin:kotlin-reflect")
}