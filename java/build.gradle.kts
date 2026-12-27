plugins {
    `java-library`
    `maven-publish`
}

group = "com.github.Paidwork-com.paidwork-connect-sdk"
version = "1.1.0"

java {
    withSourcesJar()
}

tasks.withType<JavaCompile> {
    options.release = 11
}

dependencies {
    implementation("com.google.code.gson:gson:2.13.1")
    testImplementation("junit:junit:4.13.2")
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "java"
            from(components["java"])
        }
    }
}
