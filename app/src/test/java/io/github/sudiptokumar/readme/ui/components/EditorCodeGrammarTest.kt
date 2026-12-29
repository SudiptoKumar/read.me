// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.sudiptokumar.readme.domain.model.CodeFiles
import io.github.sudiptokumar.readme.domain.model.ThemeMode
import io.github.sudiptokumar.readme.rendering.TextMateCodeHighlighter
import io.github.sudiptokumar.readme.ui.theme.DarkColorScheme
import io.github.rosemoe.sora.lang.EmptyLanguage
import io.github.rosemoe.sora.langs.textmate.TextMateLanguage
import io.github.rosemoe.sora.widget.CodeEditor
import org.eclipse.tm4e.core.grammar.IStateStack
import org.eclipse.tm4e.core.internal.oniguruma.impl.joni.JoniOnigRegExp
import org.eclipse.tm4e.core.registry.IGrammarSource
import org.eclipse.tm4e.core.registry.IRegistryOptions
import org.eclipse.tm4e.core.registry.Registry
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * v1.0.7 part B: code files colour live in Edit mode. Every scope [CodeFiles.editorScopeOf]
 * can return is registered in [EDITOR_GRAMMARS], every registered file parses and declares
 * that scope, the new editor grammars' patterns compile under joni (the engine Sora runs),
 * the md-* themes colour the standard code scopes, and the HTML/CSS grammars really tokenise
 * tags, attributes, strings, properties and embedded `<style>`/`<script>` content.
 */
@RunWith(RobolectricTestRunner::class)
class EditorCodeGrammarTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun readAsset(path: String) =
        context.assets.open(path).use { it.readBytes().toString(Charsets.UTF_8) }

    @Test
    fun everyEditorScopeIsRegisteredAndDeclaresItsScope() {
        val names = listOf(
            "a.html", "a.xml", "a.css", "a.scss", "a.less", "a.js", "a.jsx", "a.ts", "a.py",
            "a.java", "a.kt", "a.scala", "a.groovy", "a.c", "a.cpp", "a.cs", "a.php", "a.rb",
            "a.go", "a.rs", "a.swift", "a.dart", "a.sql", "a.json", "a.jsonc", "a.yaml",
            "a.toml", "a.sh", "a.ps1", "a.bat", "a.lua", "a.pl", "a.r", "a.jl", "a.graphql",
            "a.http", "a.ini", "a.csv", "a.tsv", "a.md", "Dockerfile",
        )
        for (name in names) {
            val scope = CodeFiles.editorScopeOf(name)
            assertTrue("$name has an editor scope", scope != null)
            assertTrue("$name scope $scope is registered", scope in EDITOR_GRAMMARS)
        }
        for ((scope, asset) in EDITOR_GRAMMARS) {
            val grammar = JSONObject(readAsset(asset))
            assertEquals("$asset declares its scope", scope, grammar.getString("scopeName"))
            assertTrue("$asset has patterns", grammar.getJSONArray("patterns").length() > 0)
        }
    }

    @Test
    fun newEditorGrammarPatternsCompileUnderJoni() {
        // The grammars written for the editor: everything registered here that the reader's
        // registry (upstream files, already pinned by TextMateGrammarCompileTest) and the
        // Markdown grammar do not already cover.
        val upstream = TextMateCodeHighlighter.GRAMMAR_ASSETS.values.toSet() +
            "textmate/markdown/markdown.tmLanguage.json"
        val failures = ArrayList<String>()
        for (asset in EDITOR_GRAMMARS.values.filter { it !in upstream }) {
            val patterns = ArrayList<Pair<String, String>>()
            collectPatterns(JSONObject(readAsset(asset)), patterns)
            assertTrue("$asset has ${patterns.size} patterns", patterns.size >= 5)
            for ((key, pattern) in patterns) {
                val compiled = if (key == "end" || key == "while") {
                    pattern.replace(Regex("""\\(\d+)"""), "x")
                } else {
                    pattern
                }
                runCatching { JoniOnigRegExp(compiled) }.onFailure {
                    failures += "$asset $key: ${it.cause?.message ?: it.message} :: $pattern"
                }
            }
        }
        assertEquals("patterns joni rejects", emptyList<String>(), failures)
    }

    @Test
    fun themesColourTheStandardCodeScopes() {
        val required = listOf(
            "keyword", "keyword.control", "string", "constant.numeric", "constant.language",
            "entity.name.tag", "entity.other.attribute-name", "support.type.property-name",
            "variable", "entity.name.function", "support.class", "support.type", "comment",
            "punctuation",
        )
        for (theme in listOf("md-dark", "md-amoled", "md-light")) {
            val rules = JSONObject(readAsset("textmate/$theme.json")).getJSONArray("tokenColors")
            val scopes = HashSet<String>()
            for (i in 0 until rules.length()) {
                when (val scope = rules.getJSONObject(i).get("scope")) {
                    is JSONArray -> for (j in 0 until scope.length()) scopes += scope.getString(j)
                    is String -> scopes += scope
                }
            }
            for (scope in required) {
                assertTrue("$theme colours $scope", scope in scopes)
            }
        }
    }

    @Test
    fun htmlGrammarColoursTagsAttributesStringsAndEmbeddedCode() {
        val registry = editorRegistry()
        val html = registry.loadGrammar("text.html.basic")!!
        var state: IStateStack? = null
        fun scopesAt(line: String, probe: String): List<String> {
            val result = html.tokenizeLine(line, state, null)
            state = result.ruleStack
            val at = line.indexOf(probe)
            check(at >= 0) { "'$probe' not in '$line'" }
            return result.tokens.first { at >= it.startIndex && at < it.endIndex }.scopes
        }
        assertTrue("tag", "entity.name.tag.html" in scopesAt("<div class=\"card\">", "div"))
        state = null
        assertTrue(
            "attribute",
            "entity.other.attribute-name" in scopesAt("<div class=\"card\">", "class"),
        )
        state = null
        assertTrue("string", "string.quoted.double" in scopesAt("<div class=\"card\">", "card"))
        // Embedded CSS inside <style>, then embedded JS inside <script>.
        state = null
        scopesAt("<style>", "style")
        assertTrue(
            "embedded css property",
            "support.type.property-name.css" in scopesAt(".card { color: #EC7F61; }", "color"),
        )
        scopesAt("</style>", "style")
        scopesAt("<script>", "script")
        assertTrue(
            "embedded js keyword",
            "keyword.control" in scopesAt("const total = 1;", "const"),
        )
    }

    @Test
    fun cssAndPythonGrammarsColourTheirBasics() {
        val registry = editorRegistry()
        val css = registry.loadGrammar("source.css")!!
        fun cssScopes(line: String, probe: String): List<String> {
            val at = line.indexOf(probe)
            return css.tokenizeLine(line, null, null).tokens
                .first { at >= it.startIndex && at < it.endIndex }.scopes
        }
        val rule = ".card { color: #EC7F61; margin: 0px; }"
        assertTrue("property", "support.type.property-name.css" in cssScopes(rule, "color"))
        assertTrue("hex", "constant.other.color.rgb-value.css" in cssScopes(rule, "#EC7F61"))
        assertTrue("number", "constant.numeric.css" in cssScopes(rule, "0px"))

        val python = registry.loadGrammar("source.python")!!
        fun pyScopes(line: String, probe: String): List<String> {
            val at = line.indexOf(probe)
            return python.tokenizeLine(line, null, null).tokens
                .first { at >= it.startIndex && at < it.endIndex }.scopes
        }
        assertTrue("def", "keyword.control" in pyScopes("def total(items):", "def"))
        assertTrue("fn name", "entity.name.function.python" in pyScopes("def total(items):", "total"))
        assertTrue("string", "string.quoted.double.python" in pyScopes("x = \"hi\"  # note", "hi"))
        assertTrue("comment", "comment.line.python" in pyScopes("x = \"hi\"  # note", "note"))
    }

    @Test
    fun switchingCodeScopesReinstallsOnlyOnChange() {
        val editor = CodeEditor(context)
        setupTextMateHighlighting(
            context, editor, ThemeMode.DARK, DarkColorScheme,
            plainText = false, editorScope = CodeFiles.editorScopeOf("GiftHub.html"),
        )
        assertTrue(editor.editorLanguage is TextMateLanguage)
        val html = editor.editorLanguage

        // Every keystroke runs this: the same scope must be a no-op, same instance.
        applyEditorLanguage(editor, CodeFiles.editorScopeOf("GiftHub.html"))
        assertSame("unchanged scope is a no-op", html, editor.editorLanguage)

        applyEditorLanguage(editor, CodeFiles.editorScopeOf("style.css"))
        assertTrue(editor.editorLanguage is TextMateLanguage)
        assertTrue("a new scope reinstalls", editor.editorLanguage !== html)

        // Unknown language and .txt edit plain, never crash.
        applyEditorLanguage(editor, CodeFiles.editorScopeOf("file.xyz123"))
        assertEquals(EmptyLanguage::class.java, editor.editorLanguage.javaClass)
        applyEditorLanguage(editor, CodeFiles.editorScopeOf("notes.txt"))
        assertEquals(EmptyLanguage::class.java, editor.editorLanguage.javaClass)

        applyEditorLanguage(editor, CodeFiles.editorScopeOf("README.md"))
        assertTrue(editor.editorLanguage is TextMateLanguage)
    }

    private fun editorRegistry(): Registry = Registry(
        object : IRegistryOptions {
            override fun getGrammarSource(scopeName: String): IGrammarSource? {
                val asset = EDITOR_GRAMMARS[scopeName] ?: return null
                return IGrammarSource.fromString(
                    IGrammarSource.ContentType.JSON, readAsset(asset),
                )
            }
        },
    )

    /** Every `match`, `begin`, `end` and `while` regex in [node], however deeply nested. */
    private fun collectPatterns(node: Any?, into: MutableList<Pair<String, String>>) {
        when (node) {
            is JSONObject -> node.keys().forEach { key ->
                val value = node.get(key)
                if (key in REGEX_KEYS && value is String) into += key to value
                else collectPatterns(value, into)
            }
            is JSONArray -> for (i in 0 until node.length()) collectPatterns(node.get(i), into)
        }
    }

    private companion object {
        val REGEX_KEYS = setOf("match", "begin", "end", "while")
    }
}
