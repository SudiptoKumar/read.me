// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.rendering

import android.content.Context
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import io.github.sudiptokumar.readme.ui.theme.DarkColorScheme
import org.commonmark.node.FencedCodeBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * An unlabeled fence whose text strongly looks like JSON is coloured with the json grammar
 * ([JsonLikeCode]): specification blocks paste `Endpoint:`/`Body:` labels around a JSON object
 * with no language on the fence, and used to render plain monochrome. Explicit fences, `text`
 * included, and unlabeled prose stay exactly as they were.
 */
@RunWith(RobolectricTestRunner::class)
class JsonAutoDetectTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val highlighting = CodeHighlighting(
        TextMateCodeHighlighter(context.assets::open),
        scope = null,
        Prism4jCodeHighlighter(),
    )

    private val jsonObject = """
        {
          "subject_id": "uuid",
          "day": 2,
          "room": "Lab Building 205"
        }
    """.trimIndent()

    /** Karn's specification shape: label lines around the JSON, no language on the fence. */
    private val mixedSpec = """
        Endpoint: POST /classes
        Body:
        {
          "subject_id": "uuid",
          "day": 2,
          "room": "Lab Building 205"
        }

        Response (201 Created):
        {
          "id": "uuid",
          "credits": 5
        }
    """.trimIndent()

    private fun node(fence: String, code: String) = FencedCodeBlock().apply {
        info = fence
        literal = "$code\n"
    }

    private fun bind(fence: String, code: String): TextView {
        val markwon = buildReadMeMarkwon(context, DarkColorScheme)
        val entry = FencedCodeBlockEntry(
            context,
            colorScheme = DarkColorScheme,
            highlighting = highlighting,
        )
        val holder = entry.createHolder(LayoutInflater.from(context), FrameLayout(context))
        entry.bindHolder(markwon, holder, node(fence, code))
        return holder.codeView
    }

    private fun colourAt(text: CharSequence, probe: String): Int? {
        val spanned = text as Spanned
        val at = spanned.indexOf(probe)
        check(at >= 0) { "probe '$probe' not in the rendered text" }
        return spanned.getSpans(at, at + 1, ForegroundColorSpan::class.java)
            .minByOrNull { spanned.getSpanEnd(it) - spanned.getSpanStart(it) }
            ?.foregroundColor
    }

    private fun assertJsonColoured(text: CharSequence) {
        val syntax = DarkColorScheme.codeSyntax
        assertEquals("key", syntax.variable?.toArgb(), colourAt(text, "\"subject_id\""))
        assertEquals("string", syntax.string.toArgb(), colourAt(text, "\"uuid\""))
        assertEquals("number", syntax.number.toArgb(), colourAt(text, "2"))
    }

    @Test
    fun `an unlabeled JSON object is coloured`() {
        assertJsonColoured(bind("", jsonObject).text)
    }

    @Test
    fun `a mixed specification block is coloured inside the braces`() {
        val text = bind("", mixedSpec).text
        assertJsonColoured(text)
        // The label lines stay plain: no syntax colour on them.
        val syntax = DarkColorScheme.codeSyntax
        assertNotEquals(syntax.string.toArgb(), colourAt(text, "Endpoint"))
        assertNotEquals(syntax.keyword.toArgb(), colourAt(text, "Endpoint"))
    }

    @Test
    fun `unlabeled prose is not detected`() {
        val prose = "She said \"hello\" and left.\nThe note read \"meet at six\": underlined twice."
        assertFalse(JsonLikeCode.looksLikeJson(prose))
        assertNull(highlighting.engineFor("", coloursAtBind = true, literal = prose))
        assertNull(highlighting.engineFor(null, coloursAtBind = false, literal = prose))
    }

    @Test
    fun `one quoted key is not enough`() {
        assertFalse(JsonLikeCode.looksLikeJson("{ \"only\": 1 }"))
        assertTrue(JsonLikeCode.looksLikeJson(jsonObject))
        assertTrue(JsonLikeCode.looksLikeJson(mixedSpec))
    }

    @Test
    fun `an explicit text fence is never auto-detected`() {
        assertNull(highlighting.engineFor("text", coloursAtBind = true, literal = jsonObject))
        assertNull(highlighting.engineFor("plain", coloursAtBind = false, literal = jsonObject))
        val text = bind("text", jsonObject).text
        assertNotEquals(DarkColorScheme.codeSyntax.string.toArgb(), colourAt(text, "\"uuid\""))
    }

    @Test
    fun `an explicit json fence is unchanged`() {
        // Coloured by Markwon at bind, as before: no engine is offered for a short block.
        assertNull(highlighting.engineFor("json", coloursAtBind = true, literal = jsonObject))
        assertJsonColoured(bind("json", jsonObject).text)
    }
}
