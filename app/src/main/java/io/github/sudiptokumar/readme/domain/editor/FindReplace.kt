// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.editor

/**
 * Find & replace over the document's plain text (v1.0.7, Karn request): every file
 * type the editor opens — Markdown, code, TXT, HTML. Pure offsets in, pure text
 * out; the editor applies the result as one batch edit so one undo undoes it.
 */
object FindReplace {

    /** Start offsets of every non-overlapping [query] hit in [text], in order. */
    fun findAll(text: String, query: String, caseSensitive: Boolean): List<Int> {
        if (query.isEmpty() || text.isEmpty()) return emptyList()
        val hits = ArrayList<Int>()
        var from = 0
        while (from <= text.length - query.length) {
            val at = text.indexOf(query, from, ignoreCase = !caseSensitive)
            if (at < 0) break
            hits.add(at)
            from = at + query.length
        }
        return hits
    }

    /** True when [query] sits at [offset] in [text] under the case rule. */
    fun matchesAt(text: String, offset: Int, query: String, caseSensitive: Boolean): Boolean {
        if (query.isEmpty() || offset < 0 || offset + query.length > text.length) return false
        return text.regionMatches(offset, query, 0, query.length, ignoreCase = !caseSensitive)
    }

    data class ReplaceResult(val text: String, val replaced: Int, val nextOffset: Int)

    /**
     * Replace the hit at or after [fromOffset] (wrapping to the first hit), so
     * Replace walks the document like Find Next does. [nextOffset] is where the
     * caret should land: just after the inserted text.
     */
    fun replaceOne(
        text: String,
        query: String,
        replacement: String,
        caseSensitive: Boolean,
        fromOffset: Int,
    ): ReplaceResult {
        val hits = findAll(text, query, caseSensitive)
        if (hits.isEmpty()) return ReplaceResult(text, 0, fromOffset.coerceIn(0, text.length))
        val at = hits.firstOrNull { it >= fromOffset } ?: hits.first()
        val newText = text.replaceRange(at, at + query.length, replacement)
        return ReplaceResult(newText, 1, at + replacement.length)
    }

    /** Replace every hit; [nextOffset] keeps the caret near where it was. */
    fun replaceAll(
        text: String,
        query: String,
        replacement: String,
        caseSensitive: Boolean,
        caretOffset: Int = 0,
    ): ReplaceResult {
        val hits = findAll(text, query, caseSensitive)
        if (hits.isEmpty()) return ReplaceResult(text, 0, caretOffset.coerceIn(0, text.length))
        val builder = StringBuilder(text.length)
        var last = 0
        for (at in hits) {
            builder.append(text, last, at).append(replacement)
            last = at + query.length
        }
        builder.append(text, last, text.length)
        val newText = builder.toString()
        return ReplaceResult(newText, hits.size, caretOffset.coerceIn(0, newText.length))
    }
}
