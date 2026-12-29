// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Kind detection, pinned: `.txt` plain, Markdown stays Markdown, code and CSV get their viewers. */
class DocumentKindTest {

    private fun kind(name: String) = DocumentKind.fromDisplayName(name)

    @Test fun txtLower() = assertEquals(DocumentKind.PLAIN_TEXT, kind("notes.txt"))

    @Test fun txtUpper() = assertEquals(DocumentKind.PLAIN_TEXT, kind("NOTES.TXT"))

    @Test fun txtMixed() = assertEquals(DocumentKind.PLAIN_TEXT, kind("Notes.Txt"))

    @Test fun mdThenTxt() = assertEquals(DocumentKind.PLAIN_TEXT, kind("a.md.txt"))

    @Test fun md() = assertEquals(DocumentKind.MARKDOWN, kind("readme.md"))

    @Test fun markdown() = assertEquals(DocumentKind.MARKDOWN, kind("readme.markdown"))

    @Test fun mdown() = assertEquals(DocumentKind.MARKDOWN, kind("readme.mdown"))

    @Test fun txtThenMd() = assertEquals(DocumentKind.MARKDOWN, kind("a.txt.md"))

    @Test fun log() = assertEquals(DocumentKind.CODE, kind("app.log"))

    @Test fun csv() = assertEquals(DocumentKind.CSV, kind("data.csv"))

    @Test fun tsv() = assertEquals(DocumentKind.CSV, kind("data.TSV"))

    @Test fun textExtension() = assertEquals(DocumentKind.PLAIN_TEXT, kind("notes.text"))

    @Test fun html() = assertEquals(DocumentKind.CODE, kind("index.html"))

    @Test fun python() = assertEquals(DocumentKind.CODE, kind("main.PY"))

    @Test fun typescript() = assertEquals(DocumentKind.CODE, kind("app.tsx"))

    @Test fun dockerfileBare() = assertEquals(DocumentKind.CODE, kind("Dockerfile"))

    @Test fun envBare() = assertEquals(DocumentKind.CODE, kind(".env"))

    @Test fun envVariant() = assertEquals(DocumentKind.CODE, kind(".env.local"))

    @Test fun unknownExtensionStaysMarkdown() = assertEquals(DocumentKind.MARKDOWN, kind("photo.png"))

    @Test fun noExtension() = assertEquals(DocumentKind.MARKDOWN, kind("README"))

    @Test fun trailingDot() = assertEquals(DocumentKind.MARKDOWN, kind("weird."))

    @Test fun emptyName() = assertEquals(DocumentKind.MARKDOWN, kind(""))

    // "txt" without the dot is not an extension match.
    @Test fun bareTxtWord() = assertEquals(DocumentKind.MARKDOWN, kind("txt"))

    @Test fun surroundingWhitespace() = assertEquals(DocumentKind.PLAIN_TEXT, kind(" notes.txt "))
}
