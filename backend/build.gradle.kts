import com.google.devtools.ksp.gradle.KspTask
import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

plugins {
    id("application")
    kotlin("jvm") version "2.1.20"
    id("com.google.devtools.ksp") version ("2.1.20-1.0.32")
    id("org.openapi.generator") version("7.14.0")
}

group = "dev.lysmux.compMath"
version = "1.0"

application {
    mainClass.set("dev.lysmux.compMath.lab3.ApplicationKt")
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("ru.tinkoff.kora:validation-module")
    implementation("ru.tinkoff.kora:http-server-undertow")
    implementation("ru.tinkoff.kora:json-module")
    implementation("ru.tinkoff.kora:config-hocon")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:1.7.3")
    implementation("ch.qos.logback:logback-classic:1.4.8")

    testImplementation(kotlin("test"))
}

buildscript {
    dependencies {
        classpath("ru.tinkoff.kora:openapi-generator:1.2.12")
    }
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
    sourceSets.main { kotlin.srcDir("build/generated/ksp/main/kotlin") }
    sourceSets.test { kotlin.srcDir("build/generated/ksp/test/kotlin") }
}

val koraBom: Configuration by configurations.creating
configurations {
    ksp.get().extendsFrom(koraBom)
    compileOnly.get().extendsFrom(koraBom)
    api.get().extendsFrom(koraBom)
    implementation.get().extendsFrom(koraBom)
}

dependencies {
    koraBom(platform("ru.tinkoff.kora:kora-parent:1.2.12"))
    ksp("ru.tinkoff.kora:symbol-processors")
}

val openApiGenerateHttpServer = tasks.register<GenerateTask>("openApiGenerateHttpServer") {
    generatorName = "kora"
    validateSpec = true
    inputSpec = "$projectDir/src/main/resources/openapi/server/openapi.yaml".replace("\\","/")
    outputDir = "${layout.buildDirectory.dir("generated/openapi").get()}"
    val corePackage = "dev.lysmux.compMath.lab3.openapi"
    apiPackage = "${corePackage}.api"
    modelPackage = "${corePackage}.model"
    invokerPackage = "${corePackage}.invoker"
    openapiNormalizer = mapOf(
        "DISABLE_ALL" to "true"
    )
    configOptions = mapOf(
        "mode" to "kotlin-server",
        "enableServerValidation" to "true",
        "jsonAnnotations" to "kora"
    )
}
kotlin.sourceSets.main { kotlin.srcDir(openApiGenerateHttpServer.get().outputDir) }
tasks.withType<KspTask> { dependsOn(openApiGenerateHttpServer) }