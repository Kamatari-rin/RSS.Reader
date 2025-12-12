plugins {
    id("java")
}

group = "com.example.rss"
version = "1.0.0-SNAPSHOT"

repositories {
    mavenCentral()
}
extensions.configure<JavaApplication> {
    mainClass.set("com.example.rss.swing.RssSwingApp")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.0")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.0")
}

tasks.test {
    useJUnitPlatform()
}