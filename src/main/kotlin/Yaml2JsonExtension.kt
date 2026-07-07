package com.algorithmlx.yaml2json

import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property

abstract class Yaml2JsonExtension {
    abstract val inputDir: DirectoryProperty
    abstract val outputDir: DirectoryProperty
    abstract val flatJsonMarker: Property<String>
    abstract val flatSelfKey: Property<String>
}
