plugins {
    kotlin("jvm") version "1.9.22"
    application
}

group = "nz.peter"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    
    // Microsoft Graph and Azure Identity
    implementation("com.microsoft.graph:microsoft-graph:5.80.0")
    implementation("com.azure:azure-identity:1.11.1")
    
    // Metadata extraction: Apache Tika is generally best for various files (Office + Images)
    implementation("org.apache.tika:tika-core:2.9.1")
    implementation("org.apache.tika:tika-parsers-standard-package:2.9.1")
    
    // Logging
    implementation("org.slf4j:slf4j-api:2.0.12")
    implementation("ch.qos.logback:logback-classic:1.5.0")
    
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("transformer.MainKt")
}

tasks.test {
    useJUnitPlatform()
}
