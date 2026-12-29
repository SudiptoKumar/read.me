// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvParserTest {

    @Test
    fun quotedCommasQuotesAndNewlines() {
        val table = CsvParser.parse(
            "name,note\r\n\"a, b\",\"say \"\"hi\"\"\nthen more\"\r\nplain,",
            ',',
        )
        assertEquals(
            listOf(
                listOf("name", "note"),
                listOf("a, b", "say \"hi\"\nthen more"),
                listOf("plain", ""),
            ),
            table.rows,
        )
        assertFalse(table.truncated)
    }

    @Test
    fun tsvAndTrailingNewline() {
        val table = CsvParser.parse("a\tb\n1\t2\n", '\t')
        assertEquals(listOf(listOf("a", "b"), listOf("1", "2")), table.rows)
    }

    @Test
    fun emptyAndUnterminatedQuote() {
        assertEquals(emptyList<List<String>>(), CsvParser.parse("", ',').rows)
        assertEquals(listOf(listOf("a", "unterminated")), CsvParser.parse("a,\"unterminated", ',').rows)
    }

    @Test
    fun rowAndColumnCapsReportTruncation() {
        val manyRows = (1..10).joinToString("\n") { "r$it" }
        val capped = CsvParser.parse(manyRows, ',', maxRows = 3)
        assertEquals(3, capped.rows.size)
        assertTrue(capped.truncated)

        val wide = CsvParser.parse("a,b,c,d", ',', maxColumns = 2)
        assertEquals(listOf(listOf("a", "b")), wide.rows)
        assertTrue(wide.truncated)

        val exact = CsvParser.parse("a\nb\nc", ',', maxRows = 3)
        assertEquals(3, exact.rows.size)
        assertFalse(exact.truncated)
    }

    @Test
    fun aHugeFieldIsCappedAndStructureSurvives() {
        val huge = "x".repeat(100_000)
        val table = CsvParser.parse("a,$huge,b\n1,2,3", ',', maxFieldChars = 10)
        assertEquals(listOf("a", "x".repeat(10), "b"), table.rows[0])
        assertEquals(listOf("1", "2", "3"), table.rows[1])
        assertTrue(table.truncated)
        // A quoted huge field still finds its closing quote and the next column.
        val quoted = CsvParser.parse("\"$huge\",tail", ',', maxFieldChars = 5)
        assertEquals(listOf("x".repeat(5), "tail"), quoted.rows[0])
    }
}

class CodePreviewTest {

    @Test
    fun smallFileIsWhole() {
        val preview = CodePreview.cap("one\ntwo\n")
        assertEquals("one\ntwo\n", preview.text)
        assertFalse(preview.truncated)
    }

    @Test
    fun charCapTruncatesWithNoticeFlag() {
        val preview = CodePreview.cap("x".repeat(100), maxChars = 10)
        assertEquals(10, preview.text.length)
        assertTrue(preview.truncated)
    }

    @Test
    fun lineCapTruncatesWithNoticeFlag() {
        val preview = CodePreview.cap("a\nb\nc\nd", maxLines = 2)
        assertEquals("a\nb", preview.text)
        assertEquals(2, preview.shownLines)
        assertTrue(preview.truncated)
    }
}
