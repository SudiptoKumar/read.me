// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.editor

import io.github.sudiptokumar.readme.domain.markdown.MarkdownFormatting

/**
 * HTML shortcut bar actions (v1.0.7, Karn request): while editing an .html file
 * the Markdown formatting bar is wrong, so these insert tag pairs around the
 * selection (or at the caret, caret inside), a close tag for the nearest open
 * tag, and common entities. Results reuse [MarkdownFormatting.Result] so the
 * editor applies them as one undo step, exactly like a formatting button.
 */
sealed interface HtmlShortcut {
    /** Wrap selection in <[tag]>…</[tag]>; [attrs] is inserted after the tag name. */
    data class Tag(val tag: String, val attrs: String = "") : HtmlShortcut

    /** Insert the closing tag for the nearest still-open tag before the caret. */
    data object CloseTag : HtmlShortcut

    /** Insert a literal snippet (entity, doctype) at the caret. */
    data class Snippet(val text: String) : HtmlShortcut
}

object HtmlShortcuts {

    /** The bar, in order. Labels are the tag names themselves; no translation. */
    val BAR: List<HtmlShortcut> = listOf(
        HtmlShortcut.Tag("div"),
        HtmlShortcut.Tag("p"),
        HtmlShortcut.Tag("a", " href=\"\""),
        HtmlShortcut.Tag("img", " src=\"\" alt=\"\""),
        HtmlShortcut.Tag("section"),
        HtmlShortcut.Tag("button"),
        HtmlShortcut.Tag("span"),
        HtmlShortcut.Tag("h1"),
        HtmlShortcut.Tag("ul"),
        HtmlShortcut.Tag("li"),
        HtmlShortcut.CloseTag,
        HtmlShortcut.Snippet("<!--  -->"),
        HtmlShortcut.Snippet("&nbsp;"),
        HtmlShortcut.Snippet("&amp;"),
        HtmlShortcut.Snippet("&lt;"),
        HtmlShortcut.Snippet("&gt;"),
    )

    private val VOID_TAGS = setOf(
        "area", "base", "br", "col", "embed", "hr", "img", "input",
        "link", "meta", "param", "source", "track", "wbr",
    )

    private val TAG = Regex("""<\s*(/?)\s*([A-Za-z][A-Za-z0-9-]*)((?:[^>"']|"[^"]*"|'[^']*')*?)(/?)>""")

    fun apply(
        text: CharSequence,
        selectionStart: Int,
        selectionEnd: Int,
        shortcut: HtmlShortcut,
    ): MarkdownFormatting.Result {
        val start = minOf(selectionStart, selectionEnd).coerceIn(0, text.length)
        val end = maxOf(selectionStart, selectionEnd).coerceIn(0, text.length)
        return when (shortcut) {
            is HtmlShortcut.Tag -> tag(text, start, end, shortcut)
            HtmlShortcut.CloseTag -> closeTag(text, start, end)
            is HtmlShortcut.Snippet -> insert(start, end, shortcut.text, caretInsideComment(shortcut.text))
        }
    }

    private fun tag(
        text: CharSequence,
        start: Int,
        end: Int,
        shortcut: HtmlShortcut.Tag,
    ): MarkdownFormatting.Result {
        if (shortcut.tag in VOID_TAGS) {
            val snippet = "<${shortcut.tag}${shortcut.attrs}>"
            // Caret inside the first empty attribute value, else after the tag.
            val quote = snippet.indexOf("\"\"")
            return insert(start, end, snippet, if (quote >= 0) quote + 1 else snippet.length)
        }
        val open = "<${shortcut.tag}${shortcut.attrs}>"
        val close = "</${shortcut.tag}>"
        val selected = text.subSequence(start, end).toString()
        val quote = open.indexOf("\"\"")
        val caret = when {
            selected.isNotEmpty() -> start + open.length + selected.length
            quote >= 0 -> start + quote + 1
            else -> start + open.length
        }
        return MarkdownFormatting.Result(
            replacements = listOf(MarkdownFormatting.Replacement(start, end, open + selected + close)),
            selectionStart = caret,
            selectionEnd = caret,
        )
    }

    private fun closeTag(text: CharSequence, start: Int, end: Int): MarkdownFormatting.Result {
        val name = nearestOpenTag(text.subSequence(0, start)) ?: return insert(start, end, "</", 2)
        val snippet = "</$name>"
        return insert(start, end, snippet, snippet.length)
    }

    /** Nearest tag opened before the caret and not yet closed, or null. */
    fun nearestOpenTag(before: CharSequence): String? {
        val stack = ArrayList<String>()
        for (match in TAG.findAll(before)) {
            val closing = match.groupValues[1] == "/"
            val name = match.groupValues[2].lowercase()
            val selfClosing = match.groupValues[4] == "/" || name in VOID_TAGS
            when {
                closing -> {
                    val at = stack.lastIndexOf(name)
                    if (at >= 0) stack.subList(at, stack.size).clear()
                }
                !selfClosing -> stack.add(name)
            }
        }
        return stack.lastOrNull()
    }

    private fun caretInsideComment(snippet: String): Int =
        if (snippet.startsWith("<!--")) 5 else snippet.length

    private fun insert(
        start: Int,
        end: Int,
        snippet: String,
        caretInSnippet: Int,
    ): MarkdownFormatting.Result = MarkdownFormatting.Result(
        replacements = listOf(MarkdownFormatting.Replacement(start, end, snippet)),
        selectionStart = start + caretInSnippet,
        selectionEnd = start + caretInSnippet,
    )
}
