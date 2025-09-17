plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.2.3" apply false
    id("io.spring.dependency-management") version "1.1.7"
    id("maven-publish")
}

group = "com.joowons.foundation"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

allprojects {
    group = "com.joowons.foundation"
    version = "1.0.0"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "kotlin")
    apply(plugin = "kotlin-spring")
    apply(plugin = "io.spring.dependency-management")
    apply(plugin = "maven-publish")

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }

    dependencyManagement {
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:3.2.3")
        }
    }

    dependencies {
        implementation("org.springframework.boot:spring-boot-starter")
        implementation("org.jetbrains.kotlin:kotlin-reflect")
        implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")

        // Testing
        testImplementation("org.springframework.boot:spring-boot-starter-test")
        testImplementation("org.junit.jupiter:junit-jupiter")
        testImplementation("io.mockk:mockk:1.13.8")
        testImplementation("org.assertj:assertj-core")
    }

    kotlin {
        compilerOptions {
            freeCompilerArgs.addAll("-Xjsr305=strict")
        }
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }

    publishing {
        publications {
            create<MavenPublication>("maven") {
                from(components["java"])

                pom {
                    name.set("Kotlin Foundation - ${project.name}")
                    description.set("Enterprise-grade Spring Boot starter library for Kotlin applications")
                    url.set("https://github.com/joowons/kotlin-foundation")

                    licenses {
                        license {
                            name.set("MIT License")
                            url.set("https://opensource.org/licenses/MIT")
                        }
                    }

                    developers {
                        developer {
                            id.set("joowons")
                            name.set("Joowon's Development")
                            email.set("dev@joowons.com")
                        }
                    }

                    scm {
                        connection.set("scm:git:git://github.com/joowons/kotlin-foundation.git")
                        developerConnection.set("scm:git:ssh://github.com/joowons/kotlin-foundation.git")
                        url.set("https://github.com/joowons/kotlin-foundation")
                    }
                }
            }
        }

        repositories {
            maven {
                name = "local"
                url = uri("$buildDir/repo")
            }
        }
    }
}