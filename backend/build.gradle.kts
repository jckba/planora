import org.testcontainers.containers.JdbcDatabaseContainer
import java.io.File
import org.testcontainers.gradle.DatabaseType
import org.testcontainers.gradle.getContainer

buildscript {
    dependencies {
        classpath(libs.flyway.postgresql)
    }
}

plugins {
    java
    application

    alias(libs.plugins.spring.boot)
    alias(libs.plugins.jooq)
    alias(libs.plugins.flyway)

    id("jacoco")
    id("org.sonarqube") version "6.0.1.5171"
    id("org.owasp.dependencycheck") version "12.1.3"
    id("io.github.regulskimichal.testcontainers") version "0.2.1"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(
            libs.versions.java.get().toInt()
        )
    }
}

val envFile = File(rootProject.projectDir, "infra/docker/.env")

val envProperties = if (envFile.exists()) {
    envFile.readLines()
        .filter { it.isNotBlank() && !it.trimStart().startsWith("#") }
        .map { it.split("=", limit = 2) }
        .filter { it.size == 2 }
        .associate { it[0].trim() to it[1].trim() }
} else {
    emptyMap()
}

fun env(name: String, default: String? = null): String =
    System.getenv(name)
        ?: envProperties[name]
        ?: default
        ?: error("Environment variable $name is not set")

val dbMigrationDir = "${rootProject.projectDir}/database/src/main/resources/db/migration"

testcontainers {
    jdbcContainer("postgres", DatabaseType.POSTGRESQL) {
        image("postgres:18-alpine")
        databaseName("planora")
        username("planora")
        password("planora")
        trackedFiles.from(dbMigrationDir)
    }
}

sonar {
    properties {
        property("sonar.projectKey", "jckba_planora")
        property("sonar.organization", "jckba")
        property("sonar.host.url", "https://sonarcloud.io")
        property("sonar.exclusions", "**/com/planora/persistence/jooq/**")
        property("sonar.coverage.jacoco.xmlReportPaths", "${layout.buildDirectory.get()}/reports/jacoco/test/jacocoTestReport.xml")
    }
}

dependencyCheck {
    formats = listOf("HTML")
    failBuildOnCVSS = 11.0f

    nvd {
        apiKey = System.getenv("NVD_API_KEY") ?: ""
        maxRetryCount = 5
        delay = 4000
    }

    analyzers {
        ossIndex {
            enabled = false
        }
        nodeAudit {
            enabled = false
        }
        nodePackage {
            enabled = false
        }
        kev {
            enabled = false
        }
        centralEnabled = false
    }
}


flyway {
    user = "planora"
    password = "planora"
    schemas = arrayOf("planora")
    locations = arrayOf(
        "filesystem:$dbMigrationDir"
    )
}

jooq {
    configuration {
        jdbc {
            driver = "org.postgresql.Driver"
            url = ""
            user = "planora"
            password = "planora"
        }
        generator {
            database {
                name = "org.jooq.meta.postgres.PostgresDatabase"
                inputSchema = "planora"
                includes = ".*"
                excludes = "(?i:flyway_schema_history|regexp_matches|regexp_split_to_table)"
                forcedTypes {
                    forcedType {
                        name = "VARCHAR"
                        includeTypes = "(?i:.*citext.*)"
                    }
                }
            }
            target {
                packageName = "com.planora.persistence.jooq"
                directory = layout.buildDirectory
                    .dir("generated-src/jooq")
                    .get()
                    .asFile
                    .absolutePath
            }
            generate {
                records = true
                daos = false
                pojos = false
            }

        }
    }

}

sourceSets {
    main {
        java.srcDir(layout.buildDirectory.dir("generated-src/jooq"))
    }
}

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    implementation(project(":database"))

    compileOnly(libs.lombok)
    implementation(platform(libs.spring.bom))

    implementation(libs.spring.jdbc)
    implementation(libs.spring.web)
    implementation(libs.spring.validation)
    implementation(libs.spring.flyway)

    implementation(libs.spring.jooq)
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation(libs.spring.security)

    implementation(libs.jjwt.api)
    implementation(libs.spring.security.oauth2.resource.server)
    implementation(libs.spring.security.oauth2.client)
    implementation("org.springframework.boot:spring-boot-starter-mail")

    jooqCodegen(libs.postgresql)

    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.jjwt.impl)
    runtimeOnly(libs.jjwt.jackson)

    "testcontainersClasspath"("org.testcontainers:testcontainers-postgresql:2.0.5")

    annotationProcessor(libs.lombok)

    testCompileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)
    testImplementation(platform(libs.spring.bom))
    testImplementation(libs.spring.starter.test)
    testImplementation(libs.spring.starter.webmvc.test)
    testImplementation(libs.spring.security.test)
    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.springframework.boot:spring-boot-starter-jdbc-test")

    mockitoAgent("org.mockito:mockito-core:5.21.0") {
        isTransitive = false
    }
}

val postgresProvider = testcontainers.getContainer<JdbcDatabaseContainer<*>>("postgres")

tasks.named<org.flywaydb.gradle.task.FlywayMigrateTask>("flywayMigrate") {
    usesService(testcontainers.service)
    doFirst {
        testcontainers.service.get()
        val db = postgresProvider.get()
        if (!db.isRunning) {
            db.start()
        }
        url = db.jdbcUrl
        user = db.username
        password = db.password
    }
}

tasks.named<org.jooq.codegen.gradle.CodegenTask>("jooqCodegen") {
    dependsOn("flywayMigrate")
    usesService(testcontainers.service)
    doFirst {
        val db = postgresProvider.get()
        jooq.configuration {
            jdbc {
                url = db.jdbcUrl
                user = db.username
                password = db.password
            }
        }
    }
}


tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    doFirst {
        environment("POSTGRES_HOST", env("POSTGRES_HOST"))
        environment("POSTGRES_PORT", env("POSTGRES_PORT"))
        environment("POSTGRES_DB", env("POSTGRES_DB"))
        environment("POSTGRES_USER", env("POSTGRES_USER"))
        environment("POSTGRES_PASSWORD", env("POSTGRES_PASSWORD"))
    }
}


tasks.compileJava {
    dependsOn(tasks.jooqCodegen)
}

tasks.test {
    useJUnitPlatform()
    jvmArgs(
        "-javaagent:${mockitoAgent.asPath}",
        "-Xshare:off"
    )
    finalizedBy(tasks.jacocoTestReport)
}
tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        html.required.set(true)
        xml.required.set(true)
        csv.required.set(false)
    }

    classDirectories.setFrom(
        files(classDirectories.files.map {
            fileTree(it) {
                exclude("com/planora/persistence/jooq/**")
            }
        })
    )
}

tasks.bootJar {
    archiveFileName.set("planora-backend.jar")
}

tasks.jar {
    enabled = false
}
