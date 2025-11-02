package com.github.furkaanasik.envfilerunner.parser

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.nio.file.Files

class EnvFileParserTest {

    @Test
    fun testParseSimpleEnvFile() {
        val lines = listOf(
            "API_KEY=12345abc",
            "DB_HOST=localhost",
            "DB_PORT=5432"
        )

        val result = EnvFileParser.parseLines(lines)

        assertEquals(3, result.size)
        assertEquals("12345abc", result["API_KEY"])
        assertEquals("localhost", result["DB_HOST"])
        assertEquals("5432", result["DB_PORT"])
    }

    @Test
    fun testParseWithComments() {
        val lines = listOf(
            "# Database Configuration",
            "DB_HOST=localhost",
            "# API Settings",
            "API_KEY=secret",
            "## Another comment",
            "DEBUG=true"
        )

        val result = EnvFileParser.parseLines(lines)

        assertEquals(3, result.size)
        assertEquals("localhost", result["DB_HOST"])
        assertEquals("secret", result["API_KEY"])
        assertEquals("true", result["DEBUG"])
        assertFalse(result.containsKey("#"))
    }

    @Test
    fun testParseWithEmptyLines() {
        val lines = listOf(
            "API_KEY=test",
            "",
            "   ",
            "DB_HOST=localhost",
            "",
            "DEBUG=true"
        )

        val result = EnvFileParser.parseLines(lines)

        assertEquals(3, result.size)
        assertEquals("test", result["API_KEY"])
        assertEquals("localhost", result["DB_HOST"])
        assertEquals("true", result["DEBUG"])
    }

    @Test
    fun testParseWithEqualsInValue() {
        val lines = listOf(
            "CONNECTION_STRING=Server=localhost;Port=5432",
            "MATH_EXPRESSION=2+2=4",
            "URL=https://example.com?param=value"
        )

        val result = EnvFileParser.parseLines(lines)

        assertEquals(3, result.size)
        assertEquals("Server=localhost;Port=5432", result["CONNECTION_STRING"])
        assertEquals("2+2=4", result["MATH_EXPRESSION"])
        assertEquals("https://example.com?param=value", result["URL"])
    }

    @Test
    fun testParseEmptyFile() {
        val lines = emptyList<String>()
        val result = EnvFileParser.parseLines(lines)

        assertTrue(result.isEmpty())
    }

    @Test
    fun testParseWithWhitespace() {
        val lines = listOf(
            "  API_KEY  =  test123  ",
            "DB_HOST=localhost",
            " DEBUG = true "
        )

        val result = EnvFileParser.parseLines(lines)

        assertEquals(3, result.size)
        assertEquals("test123", result["API_KEY"])
        assertEquals("localhost", result["DB_HOST"])
        assertEquals("true", result["DEBUG"])
    }

    @Test
    fun testParseInvalidLines() {
        val lines = listOf(
            "VALID_KEY=value",
            "InvalidLineWithoutEquals",
            "=ValueWithoutKey",
            "ANOTHER_VALID=test"
        )

        val result = EnvFileParser.parseLines(lines)

        assertEquals(2, result.size)
        assertEquals("value", result["VALID_KEY"])
        assertEquals("test", result["ANOTHER_VALID"])
    }

    @Test
    fun testParseNonExistentFile() {
        val result = EnvFileParser.parse("/path/to/nonexistent/file.env")
        assertTrue(result.isEmpty())
    }

    @Test
    fun testParseActualFile() {
        // Create a temporary .env file
        val tempFile = Files.createTempFile("test", ".env").toFile()
        tempFile.writeText("""
            # Test configuration
            API_KEY=test123
            DB_HOST=localhost
            DB_PORT=5432
        """.trimIndent())

        try {
            val result = EnvFileParser.parse(tempFile.absolutePath)

            assertEquals(3, result.size)
            assertEquals("test123", result["API_KEY"])
            assertEquals("localhost", result["DB_HOST"])
            assertEquals("5432", result["DB_PORT"])
        } finally {
            tempFile.delete()
        }
    }

    @Test
    fun testParseWithQuotes() {
        val lines = listOf(
            "MESSAGE=\"Hello World\"",
            "PATH='/usr/local/bin'",
            "UNQUOTED=value"
        )

        val result = EnvFileParser.parseLines(lines)

        assertEquals(3, result.size)
        // Note: This parser keeps quotes as-is
        assertEquals("\"Hello World\"", result["MESSAGE"])
        assertEquals("'/usr/local/bin'", result["PATH"])
        assertEquals("value", result["UNQUOTED"])
    }

    @Test
    fun testParseEmptyValue() {
        val lines = listOf(
            "EMPTY_VALUE=",
            "NORMAL_VALUE=test",
            "ANOTHER_EMPTY="
        )

        val result = EnvFileParser.parseLines(lines)

        assertEquals(3, result.size)
        assertEquals("", result["EMPTY_VALUE"])
        assertEquals("test", result["NORMAL_VALUE"])
        assertEquals("", result["ANOTHER_EMPTY"])
    }
}
