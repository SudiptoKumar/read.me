// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.model

/**
 * Code / CSV file recognition and the language name the existing highlighters understand.
 *
 * [languageOf] returns a fence-style language (`python`, `ts`, `markup`, ...) that
 * `CodeHighlighting.engineFor` already routes to Prism4j or to a bundled TextMate grammar, or
 * null for a code file with no bundled grammar (still shown with line numbers, just plain).
 * Nothing here reads file content, so a misnamed file is never second-guessed.
 */
object CodeFiles {

    /** Extension (lowercase, no dot) to highlight language; null value = code, no grammar. */
    private val LANGUAGES: Map<String, String?> = mapOf(
        "html" to "markup", "htm" to "markup", "xhtml" to "markup", "xml" to "markup",
        "svg" to "markup", "vue" to "markup", "svelte" to "markup",
        "css" to "css", "scss" to "css", "sass" to "css", "less" to "css",
        "js" to "javascript", "mjs" to "javascript", "cjs" to "javascript", "jsx" to "javascript",
        "ts" to "ts", "tsx" to "ts", "mts" to "ts", "cts" to "ts",
        "py" to "python", "pyw" to "python", "pyi" to "python",
        "java" to "java", "kt" to "kotlin", "kts" to "kotlin", "scala" to "scala", "sc" to "scala",
        "groovy" to "groovy", "gradle" to "groovy",
        "c" to "c", "h" to "c", "cpp" to "cpp", "cxx" to "cpp", "cc" to "cpp", "hpp" to "cpp", "hh" to "cpp",
        "cs" to "csharp", "php" to "php", "rb" to "rb", "go" to "go", "rs" to "rs",
        "swift" to "swift", "sql" to "sql", "json" to "json", "jsonc" to "jsonc",
        "yaml" to "yaml", "yml" to "yaml", "toml" to "toml",
        "sh" to "bash", "bash" to "bash", "zsh" to "bash", "fish" to "bash",
        "ps1" to "powershell", "bat" to "bat", "cmd" to "bat",
        "lua" to "lua", "pl" to "perl", "pm" to "perl", "r" to "r", "jl" to "julia",
        "dart" to "dart", "clj" to "clojure", "cljs" to "clojure", "cljc" to "clojure",
        "graphql" to "graphql", "gql" to "graphql", "http" to "http", "rest" to "http",
        "diff" to "diff", "patch" to "diff",
        "dockerfile" to "dockerfile", "containerfile" to "dockerfile",
        "ini" to "ini", "cfg" to "ini", "conf" to "ini", "properties" to "ini", "env" to "ini",
        "makefile" to "makefile", "mk" to "makefile", "tex" to "latex", "bib" to "latex",
        "csv" to "csv", "tsv" to "tsv",
        // Recognised code with no bundled grammar: line-numbered plain view, never Markdown.
        "log" to null, "ex" to null, "exs" to null, "erl" to null, "hs" to null, "ml" to null,
        "fs" to null, "fsx" to null, "vb" to null, "pas" to null, "d" to null, "nim" to null,
        "zig" to null, "v" to null, "sol" to null, "proto" to null, "cmake" to null,
        "gitignore" to null, "dockerignore" to null, "editorconfig" to "ini",
    )

    private val MARKDOWN_EXTENSIONS = setOf("md", "markdown", "mdown", "mkd", "mkdn")
    private val PLAIN_EXTENSIONS = setOf("txt", "text")

    /** Bare names (lowercase) that are code even with no extension, and their language. */
    private val BARE_NAMES: Map<String, String?> = mapOf(
        "dockerfile" to "dockerfile",
        "containerfile" to "dockerfile",
        "makefile" to "makefile",
        "gnumakefile" to "makefile",
        "cmakelists.txt" to null,
        ".env" to "ini",
        ".envrc" to "bash",
        ".gitignore" to null,
        ".dockerignore" to null,
        ".editorconfig" to "ini",
        ".bashrc" to "bash",
        ".zshrc" to "bash",
        ".profile" to "bash",
    )

    /** The file name part of [displayName], trimmed and without any folder prefix. */
    fun baseName(displayName: String): String =
        displayName.trim().substringAfterLast('/').substringAfterLast('\\')

    /** Lowercase extension without the dot, or "" when there is none. `.env` has none here. */
    fun extensionOf(displayName: String): String {
        val name = baseName(displayName)
        val dot = name.lastIndexOf('.')
        if (dot <= 0 || dot == name.lastIndex) return ""
        return name.substring(dot + 1).lowercase()
    }

    /** Dockerfile.dev / Containerfile.prod style variants are still Dockerfiles. */
    private fun bareVariantLanguage(name: String): String? = when {
        name.startsWith("dockerfile.") -> "dockerfile"
        name.startsWith("containerfile.") -> "containerfile"
        name.startsWith(".env.") -> "ini"
        else -> null
    }

    fun kindOf(displayName: String): DocumentKind {
        val name = baseName(displayName).lowercase()
        if (name in BARE_NAMES || bareVariantLanguage(name) != null) return DocumentKind.CODE
        return when (val ext = extensionOf(displayName)) {
            in MARKDOWN_EXTENSIONS -> DocumentKind.MARKDOWN
            in PLAIN_EXTENSIONS -> DocumentKind.PLAIN_TEXT
            "csv", "tsv" -> DocumentKind.CSV
            in LANGUAGES -> DocumentKind.CODE
            else -> DocumentKind.MARKDOWN
        }
    }

    /** Highlight language for [displayName], or null when plain / no bundled grammar. */
    fun languageOf(displayName: String): String? {
        val name = baseName(displayName).lowercase()
        if (name in BARE_NAMES) return BARE_NAMES[name]
        bareVariantLanguage(name)?.let { return it }
        return LANGUAGES[extensionOf(displayName)]
    }

    /**
     * TextMate scope for live syntax colouring in the editor (v1.0.7), or null for plain text:
     * `.txt`, an unknown extension and a recognised code file with no bundled editor grammar all
     * edit monochrome rather than guessing. Markdown keeps its grammar. Every non-null scope is
     * registered in `Editor.kt` (`EDITOR_GRAMMARS`); the editor test pins the two together.
     * CSV/TSV scopes exist here, but MainScreen still forces CSV plain in the editor.
     */
    fun editorScopeOf(displayName: String): String? {
        val name = baseName(displayName).lowercase()
        when {
            name.startsWith("dockerfile.") || name.startsWith("containerfile.") ->
                return "source.dockerfile"
            name.startsWith(".env.") -> return "source.ini"
        }
        return when (name) {
            "dockerfile", "containerfile" -> "source.dockerfile"
            ".env", ".editorconfig" -> "source.ini"
            ".envrc", ".bashrc", ".zshrc", ".profile" -> "source.shell"
            ".gitignore", ".dockerignore", "makefile", "gnumakefile", "cmakelists.txt" -> null
            else -> EDITOR_SCOPES[extensionOf(displayName)]
        }
    }

    /** Extension (lowercase, no dot) to editor TextMate scope; absent = plain in the editor. */
    private val EDITOR_SCOPES: Map<String, String> = mapOf(
        "md" to "text.html.markdown", "markdown" to "text.html.markdown",
        "mdown" to "text.html.markdown", "mkd" to "text.html.markdown",
        "mkdn" to "text.html.markdown",
        "html" to "text.html.basic", "htm" to "text.html.basic", "xhtml" to "text.html.basic",
        "vue" to "text.html.basic", "svelte" to "text.html.basic",
        "xml" to "text.xml", "svg" to "text.xml",
        "css" to "source.css", "scss" to "source.css.scss", "sass" to "source.css.scss",
        "less" to "source.css.less",
        "js" to "source.js", "mjs" to "source.js", "cjs" to "source.js",
        "jsx" to "source.js.jsx",
        "ts" to "source.ts", "tsx" to "source.ts", "mts" to "source.ts", "cts" to "source.ts",
        "py" to "source.python", "pyw" to "source.python", "pyi" to "source.python",
        "java" to "source.java", "kt" to "source.kotlin", "kts" to "source.kotlin",
        "scala" to "source.scala", "sc" to "source.scala",
        "groovy" to "source.groovy", "gradle" to "source.groovy",
        "c" to "source.c", "h" to "source.c",
        "cpp" to "source.cpp", "cxx" to "source.cpp", "cc" to "source.cpp",
        "hpp" to "source.cpp", "hh" to "source.cpp",
        "cs" to "source.cs", "php" to "source.php", "rb" to "source.ruby",
        "go" to "source.go", "rs" to "source.rust", "swift" to "source.swift",
        "sql" to "source.sql", "json" to "source.json", "jsonc" to "source.json.comments",
        "yaml" to "source.yaml", "yml" to "source.yaml", "toml" to "source.toml",
        "sh" to "source.shell", "bash" to "source.shell", "zsh" to "source.shell",
        "fish" to "source.shell",
        "ps1" to "source.powershell", "bat" to "source.batchfile", "cmd" to "source.batchfile",
        "lua" to "source.lua", "pl" to "source.perl", "pm" to "source.perl",
        "r" to "source.r", "jl" to "source.julia", "dart" to "source.dart",
        "graphql" to "source.graphql", "gql" to "source.graphql",
        "http" to "source.http", "rest" to "source.http",
        "dockerfile" to "source.dockerfile", "containerfile" to "source.dockerfile",
        "ini" to "source.ini", "cfg" to "source.ini", "conf" to "source.ini",
        "properties" to "source.ini", "env" to "source.ini", "editorconfig" to "source.ini",
        "csv" to "text.csv", "tsv" to "text.tsv",
    )

    fun isHtml(displayName: String): Boolean = extensionOf(displayName) in setOf("html", "htm", "xhtml")

    /** Delimiter for a CSV-kind file: tab for `.tsv`, comma otherwise. */
    fun delimiterOf(displayName: String): Char = if (extensionOf(displayName) == "tsv") '\t' else ','

    /** Short label for the viewer header, e.g. `PYTHON`, `HTML`, `CSV`. */
    fun labelOf(displayName: String): String {
        val name = baseName(displayName).lowercase()
        if (name.startsWith("dockerfile.")) return "DOCKERFILE"
        if (name.startsWith("containerfile.")) return "CONTAINERFILE"
        val ext = extensionOf(displayName)
        if (ext.isNotEmpty()) return ext.uppercase()
        return baseName(displayName).removePrefix(".").uppercase().ifEmpty { "CODE" }
    }

    /** Every extension the app opens directly; the manifest test pins the filters to this set. */
    val directOpenExtensions: Set<String> =
        MARKDOWN_EXTENSIONS + PLAIN_EXTENSIONS + LANGUAGES.keys

    /**
     * Whether a folder listing should show [displayName]: every type the app opens directly
     * (Markdown, plain text, CSV/TSV, HTML and code), plus bare code names like Dockerfile.
     * A name that is only an extension (".md") is not a file. Hidden dotfiles stay hidden in
     * folder listings, so ".env" is not listed there even though it opens directly.
     */
    fun isSupportedFile(displayName: String): Boolean {
        val name = baseName(displayName)
        if (name.startsWith(".")) return false
        if (name.lowercase() in BARE_NAMES) return true
        val ext = extensionOf(name)
        return ext.isNotEmpty() && ext in directOpenExtensions &&
            name.length > ext.length + 1
    }
}
