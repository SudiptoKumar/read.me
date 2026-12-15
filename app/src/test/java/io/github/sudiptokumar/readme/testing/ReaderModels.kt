// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.testing

import io.github.sudiptokumar.readme.domain.markdown.ReaderModel
import io.github.sudiptokumar.readme.domain.model.RenderMode
import io.github.sudiptokumar.readme.domain.usecase.ParseMarkdownHeadingsUseCase
import io.github.sudiptokumar.readme.domain.usecase.PrepareReaderModelUseCase
import io.github.sudiptokumar.readme.rendering.MarkwonRenderer

/**
 * The model the ViewModel would prepare for [content] — the same use case over the reader's own parse
 * (`provideFactory`'s wiring), run synchronously so a test that composes `MarkdownPreview` directly
 * gets exactly what production would hand it.
 */
internal fun MarkwonRenderer.readerModelFor(
    content: String,
    renderMode: RenderMode = RenderMode.MARKDOWN,
    bareLinks: Set<String> = emptySet(),
): ReaderModel = PrepareReaderModelUseCase(
    parse = ::parseForReader,
    headings = ParseMarkdownHeadingsUseCase(),
    inlineText = ::readerInlineText,
).prepare(content, renderMode, bareLinks)
