plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
    `maven-publish`
    signing
}

group = "team.0mods"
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
            id = "team.0mods.yaml2json"
            implementationClass = "com.algorithmlx.yaml2json.Yaml2JsonPlugin"
        }
    }
}

publishing {
    repositories {
        maven("https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/") {
            name = "MavenCentral"

            credentials {
                username = findProperty("maven.central.username") as String? ?: System.getenv("CENTRAL_USERNAME")
                password = findProperty("maven.central.password") as String? ?: System.getenv("CENTRAL_PASSWORD")
            }
        }
    }

    publications.withType<MavenPublication>().configureEach {
        pom {
            name = "yaml2json Gradle Plugin"
            description = "A Gradle plugin that converts all YAML files from resources directory to JSON."
            url = "https://github.com/AlgorithmLX/yaml2json"

            licenses {
                license {
                    name = "Apache License Version 2.0"
                    url = "https://www.apache.org/licenses/LICENSE-2.0.txt"
                }
            }

            developers {
                developer {
                    id = "AlgorithmLX"
                    name = "Nero"
                    email = "algorithmlx@0mods.team"
                }
            }

            scm {
                connection = "scm:git:git://github.com/AlgorithmLX/yaml2json.git"
                developerConnection = "scm:git:ssh://git@github.com/AlgorithmLX/yaml2json.git"
                url = "https://github.com/AlgorithmLX/yaml2json"
            }
        }
    }
}

signing {
    useGpgCmd()
    sign(publishing.publications)
}
