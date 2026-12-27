plugins {
    id("com.android.library")
    `maven-publish`
}

group = "com.github.Paidwork-com.paidwork-connect-sdk"
version = "1.1.0"

android {
    namespace = "com.paidwork.connect"
    compileSdk = 36
    defaultConfig {
        minSdk = 21
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.google.code.gson:gson:2.13.1")
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "android"
            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
