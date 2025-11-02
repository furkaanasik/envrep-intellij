package com.github.furkaanasik.envfilerunner.parser

import org.junit.Assert.*
import org.junit.Test

class VariableReplacerTest {

    @Test
    fun testReplaceSimpleVariable() {
        val input = "\${API_KEY}"
        val envMap = mapOf("API_KEY" to "test123")

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("test123", result)
    }

    @Test
    fun testReplaceMultipleVariables() {
        val input = "Server running on \${HOST}:\${PORT}"
        val envMap = mapOf(
            "HOST" to "localhost",
            "PORT" to "8080"
        )

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("Server running on localhost:8080", result)
    }

    @Test
    fun testReplaceNestedPattern() {
        val input = "Database URL: \${DB_HOST}:\${DB_PORT}/\${DB_NAME}"
        val envMap = mapOf(
            "DB_HOST" to "localhost",
            "DB_PORT" to "5432",
            "DB_NAME" to "myapp"
        )

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("Database URL: localhost:5432/myapp", result)
    }

    @Test
    fun testNoMatchingVariable() {
        val input = "\${MISSING_VAR}"
        val envMap = mapOf("API_KEY" to "test123")

        val result = VariableReplacer.replace(input, envMap)

        // Should keep original pattern if variable not found
        assertEquals("\${MISSING_VAR}", result)
    }

    @Test
    fun testPartialMatch() {
        val input = "API_KEY=\${API_KEY} and MISSING=\${MISSING}"
        val envMap = mapOf("API_KEY" to "secret")

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("API_KEY=secret and MISSING=\${MISSING}", result)
    }

    @Test
    fun testEmptyInput() {
        val input = ""
        val envMap = mapOf("API_KEY" to "test")

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("", result)
    }

    @Test
    fun testEmptyEnvMap() {
        val input = "\${API_KEY}"
        val envMap = emptyMap<String, String>()

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("\${API_KEY}", result)
    }

    @Test
    fun testNoVariablesToReplace() {
        val input = "Just a plain string without variables"
        val envMap = mapOf("API_KEY" to "test")

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("Just a plain string without variables", result)
    }

    @Test
    fun testReplaceInMap() {
        val envVariables = mutableMapOf(
            "API_URL" to "\${API_KEY}",
            "DEBUG_LEVEL" to "\${DEBUG}",
            "DATABASE_URL" to "\${DB_HOST}:\${DB_PORT}"
        )
        val envMap = mapOf(
            "API_KEY" to "secret123",
            "DEBUG" to "verbose",
            "DB_HOST" to "localhost",
            "DB_PORT" to "5432"
        )

        val result = VariableReplacer.replaceInMap(envVariables, envMap)

        assertEquals(3, result.size)
        assertEquals("secret123", result["API_URL"])
        assertEquals("verbose", result["DEBUG_LEVEL"])
        assertEquals("localhost:5432", result["DATABASE_URL"])
    }

    @Test
    fun testReplaceInMapWithMixedValues() {
        val envVariables = mutableMapOf(
            "WITH_VAR" to "\${API_KEY}",
            "WITHOUT_VAR" to "plainvalue",
            "MIXED" to "prefix_\${VAR}_suffix"
        )
        val envMap = mapOf(
            "API_KEY" to "test",
            "VAR" to "middle"
        )

        val result = VariableReplacer.replaceInMap(envVariables, envMap)

        assertEquals(3, result.size)
        assertEquals("test", result["WITH_VAR"])
        assertEquals("plainvalue", result["WITHOUT_VAR"])
        assertEquals("prefix_middle_suffix", result["MIXED"])
    }

    @Test
    fun testComplexVariableNames() {
        val input = "\${MY_VAR_123} and \${VAR_WITH_UNDERSCORES}"
        val envMap = mapOf(
            "MY_VAR_123" to "value1",
            "VAR_WITH_UNDERSCORES" to "value2"
        )

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("value1 and value2", result)
    }

    @Test
    fun testSameVariableMultipleTimes() {
        val input = "\${API_KEY} and \${API_KEY} and \${API_KEY}"
        val envMap = mapOf("API_KEY" to "secret")

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("secret and secret and secret", result)
    }

    @Test
    fun testSpecialCharactersInValue() {
        val input = "\${SPECIAL}"
        val envMap = mapOf("SPECIAL" to "value@with#special\$chars%")

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("value@with#special\$chars%", result)
    }

    @Test
    fun testMalformedPatterns() {
        val input = "\${UNCLOSED and \$PLAIN and {NOBRACE} and \${VALID}"
        val envMap = mapOf("VALID" to "replaced")

        val result = VariableReplacer.replace(input, envMap)

        // Only ${VALID} should be replaced
        assertEquals("\${UNCLOSED and \$PLAIN and {NOBRACE} and replaced", result)
    }

    @Test
    fun testWhitespaceInVariableName() {
        val input = "\${VAR WITH SPACE}"
        val envMap = mapOf("VAR WITH SPACE" to "value")

        val result = VariableReplacer.replace(input, envMap)

        assertEquals("value", result)
    }
}
