dependencies {
    // Core modules
    api(project(":kotlin-foundation-architecture-core"))

    // Spring Data
    api("org.springframework.boot:spring-boot-starter-data-jpa")

    // Optional cache support
    compileOnly("org.springframework.boot:spring-boot-starter-cache")
}