package com.algorithmlx.yaml2json

import groovy.json.JsonOutput
import org.yaml.snakeyaml.Yaml

object Yaml2JsonSupport {
    fun isFlatJson(lines: List<String>, marker: String): Boolean =
        lines.firstOrNull { it.isNotBlank() }
            ?.trim()
            ?.removePrefix("\uFEFF") == marker

    fun contentWithoutMarker(lines: List<String>, marker: String): List<String> {
        val firstContentIndex = lines.indexOfFirst { it.isNotBlank() }
        if (firstContentIndex == -1) return emptyList()

        val firstContentLine = lines[firstContentIndex]
            .trim()
            .removePrefix("\uFEFF")

        return if (firstContentLine == marker)
            lines.drop(firstContentIndex + 1)
        else lines
    }

    fun parseYaml(text: String): Any? {
        if (text.isBlank()) return linkedMapOf<String, Any?>()
        val parsed = Yaml().load<Any?>(text)
        return normalizeYaml(parsed) ?: linkedMapOf<String, Any?>()
    }

    private fun normalizeYaml(value: Any?): Any? = when (value) {
        null -> null
        is Map<*, *> -> {
            val result = linkedMapOf<String, Any?>()

            value.forEach { (k, v) -> result[k.toString()] = normalizeYaml(v) }

            result
        }

        is Iterable<*> -> {
            value.map { normalizeYaml(it) }
        }

        else -> value
    }

    fun flattenToStringMap(
        value: Any?,
        selfKey: String
    ): Map<String, String> {
        val result = linkedMapOf<String, String>()
        flattenInto(value, null, selfKey, result)
        return result
    }

    @Suppress("unchecked_cast")
    private fun flattenInto(value: Any?, prefix: String?, selfKey: String, result: MutableMap<String, String>) {
        when (value) {
            is Map<*, *> -> {
                val map = value as Map<String, Any?>
                if (prefix != null && map.containsKey(selfKey)) result[prefix] = flattenToString(map[selfKey])

                map.forEach { (k, child) ->
                    if (k == selfKey) return@forEach

                    val childPrefix = if (prefix == null) k else "$prefix.$k"
                    flattenInto(child, childPrefix, selfKey, result)
                }
            }
            is Iterable<*> -> {
                if (prefix == null) return

                value.forEachIndexed { i, child -> flattenInto(child, "$prefix.$i", selfKey, result) }
            }
            else -> if (prefix != null) result[prefix] = flattenToString(value)
        }
    }

    private fun flattenToString(value: Any?): String = when(value) {
        null -> ""
        is String -> value
        is Number -> value.toString()
        is Boolean -> value.toString()
        is Map<*, *>, is Iterable<*> -> JsonOutput.toJson(value)
        else -> value.toString()
    }
}