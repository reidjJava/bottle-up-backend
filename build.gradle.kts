plugins {
	java
	id("org.springframework.boot") version "3.2.1"
	id("io.spring.dependency-management") version "1.1.4"
}

group = "com.bottleup.backend"
version = "0.0.1-SNAPSHOT"

java {
	sourceCompatibility = JavaVersion.VERSION_17
}

repositories {
	mavenCentral()
}

//configurations.all {
//	exclude("org.springframework.boot", "spring-boot-starter-logging")
//}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-actuator:3.2.3")

	implementation("org.postgresql:postgresql:42.7.0")
	implementation("org.jetbrains:annotations:15.0")
	implementation("com.auth0:java-jwt:4.4.0")
	implementation("com.amazonaws:aws-java-sdk-s3:1.12.642")
	implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")
	implementation("com.google.guava:guava:33.2.0-jre")
	implementation("org.apache.commons:commons-lang3:3.14.0")
	implementation("io.micrometer:micrometer-registry-prometheus")

	annotationProcessor("org.mapstruct:mapstruct-processor:1.5.5.Final")
	implementation("org.mapstruct:mapstruct:1.5.5.Final")

	annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
