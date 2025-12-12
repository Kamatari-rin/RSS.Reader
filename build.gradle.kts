import org.gradle.api.plugins.JavaApplication
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.api.publish.maven.MavenPublication

plugins {
    java
}

allprojects {
    group = "com.example.rss"
    version = "1.0.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "maven-publish")

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
        withJavadocJar()
        withSourcesJar()
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }

    dependencies {
        testImplementation("org.junit.jupiter:junit-jupiter:5.11.0")
        testImplementation("org.assertj:assertj-core:3.26.0")
        testImplementation("org.mockito:mockito-core:5.14.0")
    }

    extensions.configure<PublishingExtension>("publishing") {
        publications {
            create<MavenPublication>("mavenJava") {
                from(components["java"])

                groupId = project.group.toString()
                artifactId = project.name
                version = project.version.toString()
            }
        }

        repositories {
            maven {
                name = "local"
                url = uri(layout.buildDirectory.dir("repo"))
            }
        }
    }
}

project(":rss-core") {

}

project(":rss-infra") {
    dependencies {
        implementation(project(":rss-core"))
        implementation("com.rometools:rome:2.1.0")
        implementation("com.rometools:rome-fetcher:1.19.0")
        implementation("com.fasterxml.jackson.core:jackson-databind:2.18.0")
        implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.0")
        implementation("org.slf4j:slf4j-api:2.0.16")
        runtimeOnly("ch.qos.logback:logback-classic:1.5.12")
    }
}

project(":rss-cli") {
    apply(plugin = "application")

    dependencies {
        implementation(project(":rss-core"))
        implementation(project(":rss-infra"))
        implementation("info.picocli:picocli:4.7.6")
    }

    extensions.configure<JavaApplication> {
        mainClass.set("com.example.rss.cli.RssReaderCli")
    }
}

project(":rss-ui-contract") {
    apply(plugin = "application")

    dependencies {
        implementation(project(":rss-core"))
    }
}

project(":rss-swing") {
    apply(plugin = "application")

    dependencies {
        implementation(project(":rss-core"))
        implementation(project(":rss-infra"))
        implementation(project(":rss-ui-contract"))
        implementation("com.miglayout:miglayout-swing:11.4.2")
        implementation("com.formdev:flatlaf:3.4")
        implementation("org.slf4j:slf4j-api:2.0.16")
    }

    extensions.configure<JavaApplication> {
        mainClass.set("com.example.rss.swing.RssSwingApp")
    }
}
