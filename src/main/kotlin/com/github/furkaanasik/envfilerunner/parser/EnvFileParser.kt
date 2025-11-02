package com.github.furkaanasik.envfilerunner.parser

import com.intellij.openapi.diagnostic.thisLogger
import java.io.File

/**
 * Parser for .env files.
 * Supports standard .env format: KEY=VALUE
 * - Ignores empty lines
 * - Ignores lines starting with #
 * - Handles equals signs in values
 */
object EnvFileParser {

    private val logger = thisLogger()

    /**
     * Parses a .env file and returns a map of environment variables.
     *
     * @param filePath Absolute path to the .env file
     * @return Map of variable names to values, empty map if file doesn't exist or is invalid
     */
    fun parse(filePath: String): Map<String, String> {
        val file = File(filePath)

        if (!file.exists()) {
            logger.warn("EnvFile not found: $filePath")
            return emptyMap()
        }

        if (!file.canRead()) {
            logger.warn("EnvFile cannot be read: $filePath")
            return emptyMap()
        }

        return try {
            parseLines(file.readLines())
        } catch (e: Exception) {
            logger.error("Error parsing .env file: $filePath", e)
            emptyMap()
        }
    }

    /**
     * Parses lines from a .env file.
     *
     * @param lines List of lines from the file
     * @return Map of variable names to values
     */
    internal fun parseLines(lines: List<String>): Map<String, String> {
        val envMap = mutableMapOf<String, String>()

        lines.forEach { line ->
            val trimmedLine = line.trim()

            // Skip empty lines and comments
            if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                return@forEach
            }

            // Parse KEY=VALUE format
            val equalsIndex = trimmedLine.indexOf('=')
            if (equalsIndex > 0) {
                val key = trimmedLine.substring(0, equalsIndex).trim()
                val value = trimmedLine.substring(equalsIndex + 1).trim()

                if (key.isNotEmpty()) {
                    envMap[key] = value
                }
            }
        }

        return envMap
    }
}
