plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
    `maven-publish`
    signing
}

group = "com.algorithmlx"
version = "1.0.0"

base {
    archivesName.set("yaml2json-gradle-plugin")
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation(localGroovy())
    implementation("org.yaml:snakeyaml:2.6")
}

java {
    withSourcesJar()
    withJavadocJar()
}

gradlePlugin {
    plugins {
        create("yaml2json") {
            id = "com.algorithmlx.yaml2json"
            implementationClass = "com.algorithmlx.yaml2json.Yaml2JsonPlugin"
        }
    }
}
