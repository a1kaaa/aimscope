allprojects {
    group = "a1ka"
    version = "1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

// Réglages communs aux modules common, client et server
subprojects {
    apply(plugin = "java")

    // Même version de Java partout
    configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    dependencies {
        "testImplementation"(platform("org.junit:junit-bom:6.0.0"))
        "testImplementation"("org.junit.jupiter:junit-jupiter")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}
