plugins {
    id("org.springframework.boot") version "3.3.3" apply false
    id("io.spring.dependency-management") version "1.1.6" apply false
    id("java") apply false
}

allprojects {
    group = "com.example.auction"
    version = "0.1.0"

    repositories {
        mavenCentral()
        maven("https://packages.confluent.io/maven/")
    }
}

subprojects {
    plugins.withId("java") {
        the<JavaPluginExtension>().apply {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }

        tasks.withType<JavaCompile> {
            options.encoding = "UTF-8"
        }
        tasks.withType<Test> {
            useJUnitPlatform()
        }
    }
}

