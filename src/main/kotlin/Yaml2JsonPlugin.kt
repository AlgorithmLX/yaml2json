package com.algorithmlx.yaml2json

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.register
import org.gradle.language.jvm.tasks.ProcessResources

class Yaml2JsonPlugin: Plugin<Project> {
    override fun apply(target: Project) {
        val extension = target.extensions.create<Yaml2JsonExtension>("yaml2json")

        extension.inputDir.convention(target.layout.projectDirectory.dir("src/main/resources"))
        extension.outputDir.convention(target.layout.buildDirectory.dir("generated/resources/yaml2json"))
        extension.flatJsonMarker.convention("__flatJson: true")
        extension.flatSelfKey.convention(".")

        val yaml2json = target.tasks.register<Yaml2JsonTask>("yaml2json") {
            inputDir.set(extension.inputDir)
            outputDir.set(extension.outputDir)
            flatJsonMarker.set(extension.flatJsonMarker)
            flatSelfKey.set(extension.flatSelfKey)

            yamlFiles.from(target.provider {
                val dir = extension.inputDir.get().asFile
                project.fileTree(dir) {
                    include("**/*.yml")
                    include("**/*.yaml")
                }
            })
        }

        target.tasks.withType(ProcessResources::class.java).configureEach {
            dependsOn(yaml2json)
            exclude("**/*.yml", "**/*.yaml")
            from(yaml2json.flatMap { it.outputDir })
        }
    }

}
