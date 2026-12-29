// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every extension Karn named opens directly, with a language the bundled engines understand. */
class CodeFilesTest {

    @Test
    fun everyNamedExtensionIsCodeOrCsv() {
        val code = listOf(
            "html", "htm", "css", "scss", "js", "mjs", "jsx", "ts", "tsx", "py", "java", "kt",
            "kts", "c", "h", "cpp", "cxx", "hpp", "cs", "php", "rb", "go", "rs", "swift", "sql",
            "json", "xml", "yaml", "yml", "toml", "sh", "bash", "zsh", "log", "ini", "conf",
            "dockerfile", "gradle", "properties", "env",
        )
        code.forEach { ext ->
            assertEquals(ext, DocumentKind.CODE, CodeFiles.kindOf("file.$ext"))
            assertEquals(ext.uppercase(), DocumentKind.CODE, CodeFiles.kindOf("FILE.${ext.uppercase()}"))
        }
        assertEquals(DocumentKind.CSV, CodeFiles.kindOf("file.csv"))
        assertEquals(DocumentKind.CSV, CodeFiles.kindOf("file.tsv"))
        assertEquals(DocumentKind.PLAIN_TEXT, CodeFiles.kindOf("file.txt"))
        assertEquals(DocumentKind.MARKDOWN, CodeFiles.kindOf("file.md"))
        assertEquals(DocumentKind.MARKDOWN, CodeFiles.kindOf("file.markdown"))
    }

    @Test
    fun languagesRouteToBundledEngines() {
        assertEquals("markup", CodeFiles.languageOf("index.html"))
        assertEquals("css", CodeFiles.languageOf("style.scss"))
        assertEquals("javascript", CodeFiles.languageOf("app.jsx"))
        assertEquals("ts", CodeFiles.languageOf("app.tsx"))
        assertEquals("python", CodeFiles.languageOf("main.py"))
        assertEquals("kotlin", CodeFiles.languageOf("Main.kt"))
        assertEquals("cpp", CodeFiles.languageOf("main.hpp"))
        assertEquals("csharp", CodeFiles.languageOf("Program.cs"))
        assertEquals("php", CodeFiles.languageOf("index.php"))
        assertEquals("rb", CodeFiles.languageOf("app.rb"))
        assertEquals("rs", CodeFiles.languageOf("main.rs"))
        assertEquals("bash", CodeFiles.languageOf("run.zsh"))
        assertEquals("yaml", CodeFiles.languageOf("ci.yml"))
        assertEquals("ini", CodeFiles.languageOf(".env"))
        assertEquals("dockerfile", CodeFiles.languageOf("Dockerfile"))
        assertEquals("groovy", CodeFiles.languageOf("build.gradle"))
        assertNull(CodeFiles.languageOf("app.log"))
    }

    @Test
    fun htmlAndDelimiterDetection() {
        assertTrue(CodeFiles.isHtml("index.htm"))
        assertTrue(CodeFiles.isHtml("INDEX.HTML"))
        assertFalse(CodeFiles.isHtml("style.css"))
        assertEquals('\t', CodeFiles.delimiterOf("data.tsv"))
        assertEquals(',', CodeFiles.delimiterOf("data.csv"))
    }

    @Test
    fun bareNameVariantsAndMixedCase() {
        assertEquals(DocumentKind.CODE, CodeFiles.kindOf("Dockerfile.dev"))
        assertEquals("dockerfile", CodeFiles.languageOf("Dockerfile.dev"))
        assertEquals("DOCKERFILE", CodeFiles.labelOf("Dockerfile.dev"))
        assertEquals("containerfile", CodeFiles.languageOf("Containerfile.prod"))
        assertEquals(DocumentKind.CODE, CodeFiles.kindOf(".envrc"))
        assertEquals("bash", CodeFiles.languageOf(".envrc"))
        assertEquals(DocumentKind.CODE, CodeFiles.kindOf("file.Py"))
        assertEquals("python", CodeFiles.languageOf("file.Py"))
        assertTrue(CodeFiles.isHtml("index.Html"))
    }

    // v1.0.7: live editor colouring picks its TextMate grammar by file name.
    @Test
    fun editorScopesByFileName() {
        assertEquals("text.html.basic", CodeFiles.editorScopeOf("GiftHub.html"))
        assertEquals("text.html.basic", CodeFiles.editorScopeOf("page.HTM"))
        assertEquals("text.xml", CodeFiles.editorScopeOf("icon.svg"))
        assertEquals("source.css", CodeFiles.editorScopeOf("style.css"))
        assertEquals("source.css.scss", CodeFiles.editorScopeOf("style.scss"))
        assertEquals("source.js", CodeFiles.editorScopeOf("app.js"))
        assertEquals("source.js.jsx", CodeFiles.editorScopeOf("App.jsx"))
        assertEquals("source.ts", CodeFiles.editorScopeOf("app.tsx"))
        assertEquals("source.python", CodeFiles.editorScopeOf("main.py"))
        assertEquals("source.java", CodeFiles.editorScopeOf("Main.java"))
        assertEquals("source.kotlin", CodeFiles.editorScopeOf("Main.kt"))
        assertEquals("source.json", CodeFiles.editorScopeOf("data.json"))
        assertEquals("source.json.comments", CodeFiles.editorScopeOf("tsconfig.jsonc"))
        assertEquals("source.yaml", CodeFiles.editorScopeOf("ci.yml"))
        assertEquals("source.sql", CodeFiles.editorScopeOf("q.sql"))
        assertEquals("source.go", CodeFiles.editorScopeOf("main.go"))
        assertEquals("source.c", CodeFiles.editorScopeOf("main.h"))
        assertEquals("source.cpp", CodeFiles.editorScopeOf("main.hpp"))
        assertEquals("source.cs", CodeFiles.editorScopeOf("Program.cs"))
        assertEquals("source.php", CodeFiles.editorScopeOf("index.php"))
        assertEquals("source.rust", CodeFiles.editorScopeOf("main.rs"))
        assertEquals("source.shell", CodeFiles.editorScopeOf("run.sh"))
        assertEquals("source.shell", CodeFiles.editorScopeOf(".bashrc"))
        assertEquals("source.dockerfile", CodeFiles.editorScopeOf("Dockerfile.dev"))
        assertEquals("source.ini", CodeFiles.editorScopeOf(".env.local"))
        assertEquals("text.html.markdown", CodeFiles.editorScopeOf("README.md"))
        assertEquals("text.html.markdown", CodeFiles.editorScopeOf("notes.markdown"))
        // Plain in the editor: text, unknown, and code with no bundled editor grammar.
        assertNull(CodeFiles.editorScopeOf("notes.txt"))
        assertNull(CodeFiles.editorScopeOf("notes.text"))
        assertNull(CodeFiles.editorScopeOf("file.xyz123"))
        assertNull(CodeFiles.editorScopeOf("noextension"))
        assertNull(CodeFiles.editorScopeOf("app.log"))
        assertNull(CodeFiles.editorScopeOf("Makefile"))
        assertNull(CodeFiles.editorScopeOf(".gitignore"))
    }

    @Test
    fun directOpenSetCoversNamedExtensions() {
        listOf("html", "py", "ts", "csv", "txt", "md", "json", "sh").forEach {
            assertTrue(it, it in CodeFiles.directOpenExtensions)
        }
    }
}
