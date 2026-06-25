plugins {
    id("org.springframework.boot") version "3.5.4"
    id("io.spring.dependency-management") version "1.1.7"

    id("com.github.ben-manes.versions") version "0.51.0"

    id("jacoco")

    val kotlinVersion = "1.9.25"
    kotlin("jvm") version kotlinVersion
    kotlin("plugin.spring") version kotlinVersion
}

group = "ru.newfintech"
version = System.getenv("SERVICE_VERSION") ?: "1.0.1"
java.sourceCompatibility = JavaVersion.VERSION_21

allprojects {
    repositories {
        maven { url = uri("https://jitpack.io") }
        all {
            if (this is MavenArtifactRepository && url.scheme == "http") {
                isAllowInsecureProtocol = true
            }
        }
    }
}

repositories {
    mavenCentral()
    maven {
        url = uri("http://89.110.99.135:8081/repository/maven-public/")
        credentials {
            username = (project.findProperty("nexusUsername") ?: "admin") as? String
            password = (project.findProperty("nexusPassword") ?: "Hh0z10OFi9n@") as? String
        }
    }
    maven { url = uri("https://jitpack.io") }
    mavenLocal()
}


dependencies {
    // platform
    val nemodevPlatformGroup = "ru.nemodev.platform"
    val nemodevPlatformVersion = "1.4.6"
    implementation("$nemodevPlatformGroup:core-starter:$nemodevPlatformVersion")
    implementation("$nemodevPlatformGroup:core-database-jdbc:$nemodevPlatformVersion")
    implementation("${nemodevPlatformGroup}:core-integration-http:${nemodevPlatformVersion}")

    // spring
    val springBootVersion = "3.5.4"
    developmentOnly("org.springframework.boot:spring-boot-docker-compose:$springBootVersion")

    // Telegram Bot
    implementation("org.telegram:telegrambots:6.9.7.1")
    implementation("org.telegram:telegrambots-spring-boot-starter:6.9.7.1")
}

jacoco {
    toolVersion = "0.8.13"
}

val excludeTestDirs = listOf(
    "**/Application*",
    "**/api/v1/controller/*",
    "**/api/v1/processor/*",
    "**/config/*",
    "**/service/*",
    "**/integration/*"
)

tasks.jacocoTestReport  {
    dependsOn(tasks.test)
    reports {
        html.required.set(true)
    }
    // Исключение пакетов/классов из подсчета покрытия
    classDirectories.setFrom(
        files(classDirectories.files.map {
            fileTree(it)
                .exclude(excludeTestDirs)
        })
    )
}

// Jacoco docs https://reflectoring.io/jacoco/
tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.jacocoTestReport)
    // Исключение пакетов/классов из подсчета покрытия
    classDirectories.setFrom(
        files(classDirectories.files.map {
            fileTree(it)
                .exclude(excludeTestDirs)
        })
    )
    violationRules {
        rule {
            isEnabled = false   // глобальное правило покрытия всего проекта тестами не менее чем 10%
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.10".toBigDecimal()
            }
        }
        rule {
            isEnabled = false   // правило покрытия каждого пакета тестами не менее чем 10%
            element = "PACKAGE"
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.10".toBigDecimal()
            }
        }
        rule {
            isEnabled = false   // правило покрытия каждого класса тестами не менее чем 10%
            element = "CLASS"
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.10".toBigDecimal()
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

tasks.check {
    finalizedBy(tasks.jacocoTestCoverageVerification)
    finalizedBy(tasks.dependencyUpdates)
}

tasks.jar {
    enabled = false
}

tasks.compileKotlin {
    kotlinOptions {
        freeCompilerArgs = listOf("-Xjsr305=strict", "-Xjvm-default=all")
        jvmTarget = "21"
    }
}

springBoot {
    buildInfo()
}
