// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.rendering

import io.github.sudiptokumar.readme.ui.theme.ReadMeColorScheme
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.core.MarkwonTheme

/**
 * Code backgrounds from the token layer (M-135). `SyntaxHighlightPlugin` sets only Markwon's inline
 * code background, and the fenced-block background falls back to it, so one value drove both. This
 * sets the two separately: fenced blocks take [ReadMeColorScheme.codeBlockBg], inline code takes
 * [ReadMeColorScheme.inlineCodeBg]. Registered AFTER `SyntaxHighlightPlugin`, so it wins.
 *
 * Also the link colour (M-219): [ReadMeColorScheme.link], instead of the TextView's `textColorLink`
 * from the platform theme.
 */
internal class CodeSurfacePlugin(private val colorScheme: ReadMeColorScheme) : AbstractMarkwonPlugin() {
    override fun configureTheme(builder: MarkwonTheme.Builder) {
        builder
            .codeBackgroundColor(colorScheme.inlineCodeBg.toArgb())
            .codeBlockBackgroundColor(colorScheme.codeBlockBg.toArgb())
            .linkColor(colorScheme.link.toArgb())
    }
}
