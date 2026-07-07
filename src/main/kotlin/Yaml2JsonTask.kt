package com.algorithmlx.yaml2json

import groovy.json.JsonOutput
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

abstract class Yaml2JsonTask: DefaultTask() {
    @get:Internal
    abstract val inputDir: DirectoryProperty

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val yamlFiles: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @get:Input
    abstract val flatJsonMarker: Property<String>

    @get:Input
    abstract val flatSelfKey: Property<String>

    @TaskAction
    fun generate() {
        val baseDir = inputDir.get().asFile
        val output = outputDir.get().asFile

        output.deleteRecursively()
        output.mkdirs()

        if (!baseDir.exists()) return

        yamlFiles.files
            .filter { it.isFile && it.extension.matches(YAML_REGEX) }
            .forEach { file ->
                val originalText = file.readText(Charsets.UTF_8)
                val originalLines = originalText.lines()

                val isFlatJson = Yaml2JsonSupport.isFlatJson(originalLines, flatJsonMarker.get())
                val yamlText = Yaml2JsonSupport.contentWithoutMarker(originalLines, flatJsonMarker.get())
                    .joinToString("\n")
                val parsedYaml = Yaml2JsonSupport.parseYaml(yamlText)

                val jsonValue = if (isFlatJson)
                    Yaml2JsonSupport.flattenToStringMap(parsedYaml, flatSelfKey.get())
                else parsedYaml

                val jsonText = JsonOutput.prettyPrint(JsonOutput.toJson(jsonValue))

                val relativeFile = file.relativeTo(baseDir)
                val relativeJsonPath = relativeFile.path.substringBeforeLast('.') + ".json"
                val jsonFile = output.resolve(relativeJsonPath)

                jsonFile.parentFile.mkdirs()
                jsonFile.writeText(jsonText, Charsets.UTF_8)
            }
    }

    companion object {
        private val YAML_REGEX = "ya?ml".toRegex(RegexOption.IGNORE_CASE)
    }
}
