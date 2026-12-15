import org.springframework.boot.gradle.tasks.bundling.BootBuildImage

plugins {
  java
  id("org.springframework.boot") version "4.2.0"
  id("io.spring.dependency-management") version "1.1.7"
  id("org.graalvm.buildtools.native") version "1.1.21"
  id("com.diffplug.spotless") version "8.12.0"
}

group = "dev.nasenov"

version = "0.5.0" // x-release-please-version

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(25)
  }
}

repositories {
  maven {
    url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
  }
  mavenCentral()
}

dependencies {
  implementation("org.springframework.boot:spring-boot-starter-webmvc")
  implementation("org.springframework.boot:spring-boot-starter-actuator")
  implementation("org.springframework.boot:spring-boot-starter-jdbc")
  implementation("org.springframework.boot:spring-boot-starter-flyway")
  implementation("org.springframework.boot:spring-boot-starter-validation")
  implementation("org.springframework.boot:spring-boot-starter-restclient")
  implementation("org.flywaydb:flyway-database-postgresql")
  implementation("tools.jackson.dataformat:jackson-dataformat-csv")
  implementation("io.micrometer:micrometer-registry-prometheus")
  implementation("net.lingala.zip4j:zip4j:2.11.6")
  compileOnly("org.projectlombok:lombok")
  annotationProcessor("org.projectlombok:lombok")
  runtimeOnly("org.postgresql:postgresql")
  testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
  testImplementation("org.springframework.boot:spring-boot-testcontainers")
  testImplementation("org.testcontainers:testcontainers-postgresql")
  testImplementation("org.testcontainers:testcontainers-junit-jupiter")
  testImplementation("org.testcontainers:testcontainers-mockserver")
  testImplementation("org.mock-server:mockserver-client-java:9.4.1")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
  useJUnitPlatform()
}

graalvmNative {
  binaries {
    named("test") {
      quickBuild.set(true)
      buildArgs.add("--initialize-at-build-time=io.github.classgraph.vfs.VfsFileSystemProvider")
    }
  }
}

tasks.named<BootBuildImage>("bootBuildImage") {
  imageName.set("ghcr.io/nasenov/${project.name}")
  tags.set(listOf("${imageName.get()}:${project.version}"))
  environment.put("BP_OCI_SOURCE", "https://github.com/nasenov/${project.name}")

  docker {
    bindHostToBuilder.set(true)
  }
}

configure<com.diffplug.gradle.spotless.SpotlessExtension> {
  java {
    target("src/*/java/**/*.java")
    shortenFullyQualifiedTypes()
    importOrder()
    removeUnusedImports()
    forbidWildcardImports()
    forbidModuleImports()
    googleJavaFormat()
  }

  kotlinGradle {
    ktfmt().googleStyle()
  }

  json {
    target("**/*.json")
    prettier()
  }

  yaml {
    target("**/*.yaml")
    prettier()
  }
}
