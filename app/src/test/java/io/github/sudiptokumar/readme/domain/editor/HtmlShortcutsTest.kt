// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HtmlShortcutsTest {

    private fun apply(text: String, start: Int, end: Int, shortcut: HtmlShortcut): Pair<String, Int> {
        val result = HtmlShortcuts.apply(text, start, end, shortcut)
        var out = text
        result.replacements.asReversed().forEach { r ->
            out = out.replaceRange(r.start, r.end, r.text)
        }
        return out to result.selectionStart
    }

    @Test
    fun tagWrapsSelectionCaretAfterText() {
        val (out, caret) = apply("hello", 0, 5, HtmlShortcut.Tag("p"))
        assertEquals("<p>hello</p>", out)
        assertEquals(8, caret)
    }

    @Test
    fun tagAtCaretPutsCaretInside() {
        val (out, caret) = apply("", 0, 0, HtmlShortcut.Tag("div"))
        assertEquals("<div></div>", out)
        assertEquals(5, caret)
    }

    @Test
    fun linkCaretLandsInHref() {
        val (out, caret) = apply("", 0, 0, HtmlShortcut.Tag("a", " href=\"\""))
        assertEquals("<a href=\"\"></a>", out)
        assertEquals(9, caret)
    }

    @Test
    fun imgIsVoidCaretInSrc() {
        val (out, caret) = apply("", 0, 0, HtmlShortcut.Tag("img", " src=\"\" alt=\"\""))
        assertEquals("<img src=\"\" alt=\"\">", out)
        assertEquals(10, caret)
    }

    @Test
    fun closeTagFindsNearestOpen() {
        assertEquals("p", HtmlShortcuts.nearestOpenTag("<div><p>text"))
        assertEquals("div", HtmlShortcuts.nearestOpenTag("<div><p>text</p>"))
        assertNull(HtmlShortcuts.nearestOpenTag("<div></div>"))
        assertNull(HtmlShortcuts.nearestOpenTag("plain <br> text"))
        val (out, _) = apply("<section><p>x", 13, 13, HtmlShortcut.CloseTag)
        assertEquals("<section><p>x</p>", out)
    }

    @Test
    fun commentSnippetCaretInside() {
        val (out, caret) = apply("", 0, 0, HtmlShortcut.Snippet("<!--  -->"))
        assertEquals("<!--  -->", out)
        assertEquals(5, caret)
    }
}
