import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("org.springframework.boot") version "3.2.0"
    id("io.spring.dependency-management") version "1.1.4"
    id("org.openapi.generator") version "7.2.0"
    kotlin("jvm") version "1.9.22"
    kotlin("plugin.spring") version "1.9.22"
}

group = "org.freekode"
version = file("version").readText().trim()

java {
    sourceCompatibility = JavaVersion.VERSION_21
}

repositories {
    mavenCentral()
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:2023.0.0")
    }
}

dependencies {

    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    implementation("org.hibernate.orm:hibernate-community-dialects:6.4.2.Final")
    implementation("org.xerial:sqlite-jdbc:3.45.0.0")
    implementation("org.liquibase:liquibase-core")

    implementation(group = "org.ehcache", name = "ehcache", classifier = "jakarta")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.junit.jupiter:junit-jupiter-engine")
    testImplementation("org.wiremock:wiremock-standalone:3.5.2")
}

springBoot {
    buildInfo()
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        freeCompilerArgs += "-Xjsr305=strict"
        jvmTarget = "21"
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
    // Exclude integration tests that require real API credentials (TrainingPeaks, TrainerRoad).
    // These pass in CI with secrets; run with -PincludeIntegrationTests to enable locally.
    if (!project.hasProperty("includeIntegrationTests")) {
        filter {
            excludeTestsMatching("*TrainingPeaksWorkoutServiceIT")
            excludeTestsMatching("*TrainerRoadWorkoutServiceIT")
        }
    }
}

tasks.bootJar {
    archiveFileName.set("${project.name}.jar")
}

// Spec-driven API: generate Kotlin models from OpenAPI spec (api/ is at repo root, sibling to boot/)
val openApiSpec = rootProject.rootDir.parentFile.resolve("api/planned-workouts-api.yaml")
val generatedApiDir = layout.buildDirectory.dir("generated/openapi").get()

openApiGenerate {
    generatorName.set("kotlin")
    inputSpec.set(openApiSpec.absolutePath)
    outputDir.set(generatedApiDir.asFile.absolutePath)
    apiPackage.set("org.freekode.tp2intervals.api.generated.api")
    modelPackage.set("org.freekode.tp2intervals.api.generated.model")
    invokerPackage.set("org.freekode.tp2intervals.api.generated.invoker")
    globalProperties.set(
        mapOf(
            "apis" to "",
            "models" to "",
            "modelDocs" to "false",
            "modelTests" to "false",
        )
    )
    additionalProperties.set(
        mapOf(
            "serializationLibrary" to "jackson",
            "useBeanValidation" to "false",
        )
    )
}

// Add generated sources to compilation (models only; exclude API client which has OkHttp deps we don't need)
sourceSets {
    main {
        java {
            srcDir("$buildDir/generated/openapi/src/main/kotlin")
            exclude("**/api/generated/api/**")
        }
    }
}

tasks.compileKotlin {
    dependsOn(tasks.openApiGenerate)
}
