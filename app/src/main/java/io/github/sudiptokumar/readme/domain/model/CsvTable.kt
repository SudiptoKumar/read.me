// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.model

/**
 * A parsed CSV/TSV document, capped for display. [rows] includes the header row first.
 * [truncated] is true when the file held more rows or columns than the caps allowed, so the
 * viewer can say so honestly instead of silently dropping data. The raw view always shows the
 * file itself (subject to the code preview cap).
 */
class CsvTable(
    val rows: List<List<String>>,
    val truncated: Boolean,
) {
    val columnCount: Int get() = rows.maxOfOrNull { it.size } ?: 0
}

/**
 * RFC 4180 style parsing: quoted fields may hold the delimiter, doubled quotes and newlines;
 * CRLF and LF both end a row; a trailing newline does not add an empty row. An unterminated
 * quote is taken as-is to the end of the file rather than failing the whole table.
 */
object CsvParser {
    const val MAX_ROWS = 2_000
    const val MAX_COLUMNS = 100

    /** A single field is capped too: one huge cell must not be held (or drawn) whole. */
    const val MAX_FIELD_CHARS = 4_096

    fun parse(
        content: String,
        delimiter: Char,
        maxRows: Int = MAX_ROWS,
        maxColumns: Int = MAX_COLUMNS,
        maxFieldChars: Int = MAX_FIELD_CHARS,
    ): CsvTable {
        val rows = ArrayList<List<String>>()
        var truncated = false
        var row = ArrayList<String>()
        val field = StringBuilder()
        var inQuotes = false
        var fieldQuoted = false
        var i = 0

        fun appendField(c: Char) {
            if (field.length < maxFieldChars) field.append(c) else truncated = true
        }

        fun endField() {
            if (row.size < maxColumns) row.add(field.toString()) else truncated = true
            field.setLength(0)
            fieldQuoted = false
        }

        fun endRow() {
            endField()
            if (rows.size < maxRows) rows.add(row) else truncated = true
            row = ArrayList()
        }

        while (i < content.length) {
            val c = content[i]
            when {
                inQuotes -> when {
                    c == '"' && i + 1 < content.length && content[i + 1] == '"' -> {
                        appendField('"')
                        i++
                    }
                    c == '"' -> inQuotes = false
                    else -> appendField(c)
                }
                c == '"' && field.isEmpty() && !fieldQuoted -> {
                    inQuotes = true
                    fieldQuoted = true
                }
                c == delimiter -> endField()
                c == '\r' -> {
                    if (i + 1 < content.length && content[i + 1] == '\n') i++
                    endRow()
                }
                c == '\n' -> endRow()
                else -> appendField(c)
            }
            i++
            if (rows.size >= maxRows && truncated) {
                // Enough to know it is truncated; do not walk a huge file to the end.
                // (Only after a row was actually dropped, so an exactly-at-cap file is whole.)
                return CsvTable(rows, truncated = true)
            }
        }
        // Last row without a trailing newline. A file ending in a newline already closed its
        // last row above, and an empty file has no rows at all.
        if (field.isNotEmpty() || row.isNotEmpty() || fieldQuoted) endRow()
        return CsvTable(rows, truncated)
    }
}

/**
 * The honest large-file cap for the code / raw viewer: at most [MAX_CHARS] characters and
 * [MAX_LINES] lines are drawn, and [Preview.truncated] tells the viewer to say so. The file
 * itself is never changed; search and copy-all still work on the whole document.
 */
object CodePreview {
    const val MAX_CHARS = 1_000_000
    const val MAX_LINES = 20_000

    /** Highlighting is capped lower: tokenising more than this can stall a phone. */
    const val MAX_HIGHLIGHT_CHARS = 400_000

    class Preview(val text: String, val truncated: Boolean, val shownLines: Int)

    fun cap(content: String, maxChars: Int = MAX_CHARS, maxLines: Int = MAX_LINES): Preview {
        var end = minOf(content.length, maxChars)
        var lines = 1
        var i = 0
        while (i < end) {
            if (content[i] == '\n') {
                lines++
                if (lines > maxLines && i + 1 < content.length) {
                    end = i
                    lines = maxLines
                    break
                }
            }
            i++
        }
        val truncated = end < content.length
        val text = if (truncated) content.substring(0, end) else content
        val shownLines = if (text.isEmpty()) 0 else lines
        return Preview(text, truncated, shownLines)
    }
}
