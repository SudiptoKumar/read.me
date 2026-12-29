// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.model

/**
 * What a document IS, recognized from its display name. Markdown and plain text keep their
 * long-standing behaviour; code files open in the colour code viewer and CSV/TSV files in the
 * table viewer (with a raw view). Detection is by extension (plus a few well-known bare file
 * names such as `Dockerfile` and `.env`), case-insensitive, never by sniffing the content.
 */
enum class DocumentKind {
    MARKDOWN,
    PLAIN_TEXT,
    CODE,
    CSV,
    ;

    companion object {
        fun fromDisplayName(displayName: String): DocumentKind = CodeFiles.kindOf(displayName)
    }
}

/** How the reader pane renders the current document. Viewing-only - never touches bytes. */
enum class RenderMode {
    MARKDOWN,
    PLAIN,
    CODE,
    CSV,
}
