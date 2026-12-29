// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import io.github.sudiptokumar.readme.domain.editor.FindReplace
import io.github.sudiptokumar.readme.domain.editor.HtmlShortcut
import io.github.sudiptokumar.readme.domain.editor.HtmlShortcuts
import io.github.sudiptokumar.readme.domain.markdown.FormatAction
import io.github.sudiptokumar.readme.domain.markdown.MarkdownFormatting
import io.github.rosemoe.sora.widget.CodeEditor

/**
 * Applies a formatting-bar button to this editor's text and selection (**M-217**; the rules live in
 * [MarkdownFormatting]).
 *
 * The edits run inside one batch edit, so a tap is ONE undo step: without the batch, the two
 * markers of a wrap would be two undo steps, and Sora would merge an insert that starts where the
 * previous one ended into that earlier action (typing included). They go through [CodeEditor.getText]
 * like typing does, so Sora's undo history and change events see them.
 *
 * The rules read the file's text, not the editor's (S8-A64): a line cut into display pieces is still
 * one line, so a heading or a list marker goes at its start, never at a piece's. Offsets cross with
 * [fileOffsetOf] and [editorOffsetOf], each mapped just before it is used.
 */
fun CodeEditor.applyFormat(action: FormatAction) {
    if (!isEditable) return
    applyEditResult(
        MarkdownFormatting.apply(
            currentFileText(),
            fileOffsetOf(cursor.left),
            fileOffsetOf(cursor.right),
            action,
        ),
    )
}

/** HTML shortcut bar tap (v1.0.7): same one-undo-step batch edit as formatting. */
fun CodeEditor.applyHtmlShortcut(shortcut: HtmlShortcut) {
    if (!isEditable) return
    applyEditResult(
        HtmlShortcuts.apply(
            currentFileText(),
            fileOffsetOf(cursor.left),
            fileOffsetOf(cursor.right),
            shortcut,
        ),
    )
}

/**
 * Find & replace in the editor (v1.0.7): replaces through the editor's own
 * text so it is one undo step and change events flow like typing. Returns how
 * many hits were replaced. [all] false replaces the hit at/after the caret.
 */
fun CodeEditor.applyFindReplace(
    query: String,
    replacement: String,
    caseSensitive: Boolean,
    all: Boolean,
): Int {
    if (!isEditable || query.isEmpty()) return 0
    val fileText = currentFileText()
    val caret = fileOffsetOf(cursor.left)
    val result = if (all) {
        FindReplace.replaceAll(fileText, query, replacement, caseSensitive, caret)
    } else {
        FindReplace.replaceOne(fileText, query, replacement, caseSensitive, caret)
    }
    if (result.replaced == 0) return 0
    // One replacement spanning the changed range keeps offsets simple; for
    // replace-all that range is the whole document, still one batch edit.
    val hits = FindReplace.findAll(fileText, query, caseSensitive)
    val from = if (all) hits.first() else hits.firstOrNull { it >= caret } ?: hits.first()
    val to = if (all) hits.last() + query.length else from + query.length
    val middle = result.text.substring(from, result.text.length - (fileText.length - to))
    applyEditResult(
        MarkdownFormatting.Result(
            replacements = listOf(MarkdownFormatting.Replacement(from, to, middle)),
            selectionStart = result.nextOffset,
            selectionEnd = result.nextOffset,
        ),
    )
    return result.replaced
}

private fun CodeEditor.applyEditResult(result: MarkdownFormatting.Result) {
    // isEditable is false while Sora is still measuring the text; an edit then would throw.
    if (!isEditable) return
    val content = text
    if (result.replacements.isEmpty()) return

    content.beginBatchEdit()
    try {
        // Last to first, so each replacement's offsets are still those of the text it was made for.
        result.replacements.asReversed().forEach { r ->
            // Mapped now: the replacements after this one have moved nothing before it.
            val start = editorOffsetOf(r.start)
            val end = editorOffsetOf(r.end)
            when {
                r.text.isEmpty() -> content.delete(start, end)
                start == end -> {
                    val at = content.indexer.getCharPosition(start)
                    content.insert(at.line, at.column, r.text)
                }
                else -> content.replace(start, end, r.text)
            }
        }
    } finally {
        content.endBatchEdit()
    }

    val start = content.indexer.getCharPosition(editorOffsetOf(result.selectionStart))
    if (result.selectionStart == result.selectionEnd) {
        setSelection(start.line, start.column)
    } else {
        val end = content.indexer.getCharPosition(editorOffsetOf(result.selectionEnd))
        setSelectionRegion(start.line, start.column, end.line, end.column)
    }
    ensureSelectionVisible()
    notifyIMEExternalCursorChange()
}
