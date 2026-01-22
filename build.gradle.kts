plugins {
    id("java")
    id("xyz.jpenilla.run-paper") version "2.3.1"
    id("de.eldoria.plugin-yml.paper") version "0.7.1"
    id("com.gradleup.shadow") version "9.0.0-rc1"
}

group = "cat.emir.leashableplayers"
version = "1.0.0"

repositories {
    mavenCentral()
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.10-R0.1-SNAPSHOT")
    compileOnly("org.projectlombok:lombok:1.18.40")
    annotationProcessor("org.projectlombok:lombok:1.18.40")
}

tasks {
    runServer {
        minecraftVersion("1.21.6")
    }

    jar.get().enabled = false

    build {
        dependsOn("shadowJar")
    }

    shadowJar {
        archiveClassifier = ""
    }
}

paper {
    authors = listOf("EmirhanTr3")
    description = "silly plugin to put your friends on leashes"
    website = "https://github.com/EmirhanTr3/LeashablePlayers"
    main = "cat.emir.leashableplayers.LeashablePlayers"
    apiVersion = "1.21.10"

    generateLibrariesJson = true
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}
