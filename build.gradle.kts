plugins {
    kotlin("jvm") version "2.2.20"
    kotlin("plugin.serialization") version "2.2.20"

    id("com.gradleup.shadow") version "9.2.2"
}

group = "dev.johnbonjour"
version = "1.3.0-WIP"

val mainClass = "${group}.${rootProject.name}.MainKt"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))

    implementation("com.github.ajalt.clikt:clikt:5.0.3")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
}

tasks.test {
    useJUnitPlatform()
}
tasks.jar.configure {
    manifest {
        attributes += "Main-Class" to mainClass
    }
}
kotlin {
    jvmToolchain(21)
}