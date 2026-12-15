// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.export

import androidx.compose.ui.graphics.Color
import io.github.sudiptokumar.readme.domain.model.PdfColors
import io.github.sudiptokumar.readme.domain.model.ThemeMode
import io.github.sudiptokumar.readme.ui.theme.AmoledColorScheme
import io.github.sudiptokumar.readme.ui.theme.DarkColorScheme
import io.github.sudiptokumar.readme.ui.theme.LightColorScheme
import io.github.sudiptokumar.readme.ui.theme.ReadMeColorScheme
import io.github.sudiptokumar.readme.ui.theme.PrintCodeColorScheme
import io.github.sudiptokumar.readme.ui.theme.PrintColorScheme

/**
 * Every colour one export draws with: [page] for the page and its prose, tables and cards, [code] for
 * code and diagrams, [pageNumber] for the footer.
 */
internal data class PdfPalette(val page: ReadMeColorScheme, val code: ReadMeColorScheme, val pageNumber: Color) {
    companion object {
        /** Today's PDF, unchanged: the footer's pure black is not Print's near-black text. */
        val PRINT = PdfPalette(PrintColorScheme, PrintCodeColorScheme, Color.Black)

        fun of(scheme: ReadMeColorScheme) = PdfPalette(scheme, scheme, scheme.primaryText)

        fun of(colors: PdfColors, theme: ThemeMode): PdfPalette = when (colors) {
            PdfColors.LIGHT_FOR_PRINTING -> PRINT
            PdfColors.MATCH_APP_THEME -> of(
                when (theme) {
                    ThemeMode.DARK -> DarkColorScheme
                    ThemeMode.AMOLED -> AmoledColorScheme
                    ThemeMode.LIGHT -> LightColorScheme
                },
            )
        }
    }
}
