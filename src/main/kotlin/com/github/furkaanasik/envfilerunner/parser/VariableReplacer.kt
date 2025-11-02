package com.github.furkaanasik.envfilerunner.parser

import com.intellij.openapi.diagnostic.thisLogger

/**
 * Replaces ${VARIABLE_NAME} patterns in strings with actual values from environment map.
 */
object VariableReplacer {

    private val logger = thisLogger()

    // Regex pattern to match ${VARIABLE_NAME}
    private val variablePattern = Regex("""\$\{([^}]+)\}""")

    /**
     * Replaces all ${VAR_NAME} patterns in the input string with values from the environment map.
     *
     * @param input The string containing ${} patterns
     * @param envMap Map of environment variable names to values
     * @return String with all patterns replaced, or original string if no matches
     */
    fun replace(input: String, envMap: Map<String, String>): String {
        if (input.isEmpty() || envMap.isEmpty()) {
            return input
        }

        return variablePattern.replace(input) { matchResult ->
            val variableName = matchResult.groupValues[1]
            val value = envMap[variableName]

            if (value != null) {
                logger.debug("Replaced \${$variableName} with value")
                value
            } else {
                logger.debug("No value found for \${$variableName}, keeping original")
                matchResult.value // Keep original ${VAR_NAME} if not found
            }
        }
    }

    /**
     * Replaces variables in a map of environment variables.
     *
     * @param envVariables Map of environment variable names to values (may contain ${} patterns)
     * @param envMap Map of environment variable names to replacement values
     * @return New map with all ${} patterns replaced
     */
    fun replaceInMap(envVariables: MutableMap<String, String>, envMap: Map<String, String>): Map<String, String> {
        return envVariables.mapValues { (key, value) ->
            replace(value, envMap)
        }
    }
}
