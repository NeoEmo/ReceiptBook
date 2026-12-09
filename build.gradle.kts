plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.diffplug.spotless") version "8.12.0"
}

group = "hexlet.code"
version = "0.0.1-SNAPSHOT"
description = "ReceiptBook"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-h2console")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    compileOnly("org.projectlombok:lombok")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    runtimeOnly("com.h2database:h2")
    runtimeOnly("org.postgresql:postgresql")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testCompileOnly("org.projectlombok:lombok")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testAnnotationProcessor("org.projectlombok:lombok")

    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Source: https://mvnrepository.com/artifact/org.mapstruct/mapstruct
    implementation("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")
    testAnnotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")

    // Source: https://mvnrepository.com/artifact/org.openapitools/jackson-databind-nullable
    implementation("org.openapitools:jackson-databind-nullable:0.2.13")
}

tasks.withType<Test> {
    useJUnitPlatform()
}


/**
 * Spotless Configuration
 * My personal Spotless config
 */
spotless {
    java {
        // Use the default importOrder configuration
        importOrder()


        leadingSpacesToTabs()
        removeUnusedImports()

        // or forbidWildcardImports(), see below
        expandWildcardImports()

        forbidModuleImports()
        shortenFullyQualifiedTypes() // replaces fully-qualified type names with simple names + imports
        replaceStaticImports() // replaces static imports with qualified references + imports, see below

        // Cleanthat will refactor your code, but it may break your style: apply it before your formatter
        cleanthat()     // has its own section below

        princeOfSpace()
            .indentStyle("TABS")
            .indentSize(1)
            .lineLength(105)
            .wrapStyle("BALANCED")
            .closingParenOnNewLine(true)
            .trailingCommas(true)
            .javaLanguageLevel(25)

        tableTestFormatter() // has its own section below

        formatAnnotations()  // fixes formatting of type annotations, see below
    }
}
