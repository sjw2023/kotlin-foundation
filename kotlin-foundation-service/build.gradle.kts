dependencies {
    // Core modules
    api(project(":kotlin-foundation-architecture-core"))
    api(project(":kotlin-foundation-cqrs"))
    api(project(":kotlin-foundation-data"))

    // Spring Transaction support
    api("org.springframework:spring-tx")

    // Spring Data for Pageable and Page
    api("org.springframework.data:spring-data-commons")
}