plugins {
    java
}

group = "io.github.animateit"
version = "1.0.0"

repositories {
    mavenCentral()
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
    maven { url = uri("https://repo.dmulloy2.net/nexus/repository/public/") }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly("net.dmulloy2:ProtocolLib:5.4.0")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks.processResources {
    filesMatching("paper-plugin.yml") {
        expand(
            "name" to project.name,
            "version" to project.version,
            "description" to project.description,
            "main" to "io.github.animateit.AnimateItPlugin",
            "api-version" to "1.21"
        )
    }
}

description = "A high-performance 3D particle rendering engine for custom weapons"
