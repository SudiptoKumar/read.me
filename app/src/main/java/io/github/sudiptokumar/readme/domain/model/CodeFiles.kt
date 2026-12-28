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
}
