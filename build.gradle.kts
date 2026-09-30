import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "1.7.21"
}

group = "kr.terre.cosmetics"
version = "1.2.1"

allprojects {
    repositories {
        maven("https://maven.hqservice.kr/repository/maven-public")
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT")
    compileOnly(project(":api-reference"))
    compileOnly("kr.hqservice:hqframework-bukkit-core:1.0.2-SNAPSHOT") {
        exclude("io.papermc.paper")
        exclude("org.spigotmc")
    }

    testImplementation("io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT")
    testImplementation(project(":api-reference"))
    testImplementation("kr.hqservice:hqframework-bukkit-core:1.0.2-SNAPSHOT") {
        exclude("io.papermc.paper")
        exclude("org.spigotmc")
    }
    compileOnly("kr.hqservice:hqframework-bukkit-command:1.0.2-SNAPSHOT") {
        exclude("io.papermc.paper")
        exclude("org.spigotmc")
    }
    testImplementation("kr.hqservice:hqframework-bukkit-command:1.0.2-SNAPSHOT") {
        exclude("io.papermc.paper")
        exclude("org.spigotmc")
    }
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testImplementation("org.mockito:mockito-core:5.12.0")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
tasks.withType<KotlinCompile>().configureEach { kotlinOptions.jvmTarget = "17" }
tasks.withType<JavaCompile>().configureEach { options.release.set(17) }

tasks {
    processResources {
        filteringCharset = "UTF-8"
        filesMatching("plugin.yml") { expand("version" to project.version) }
    }
    test { useJUnitPlatform() }
    jar {
        archiveFileName.set("${rootProject.name}-${rootProject.version}.jar")
        destinationDirectory.set(file("C:\\Users\\User\\Desktop\\마크 서버\\마크 자료\\플러그인\\TR플러그인"))
        // Allows isolated verification without changing the user's normal output path.
        providers.gradleProperty("outputDirectory").orNull?.let {
            destinationDirectory.set(file(it))
        }
    }
}
