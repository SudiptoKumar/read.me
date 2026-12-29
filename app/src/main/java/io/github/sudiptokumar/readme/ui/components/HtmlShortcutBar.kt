// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sudiptokumar.readme.R
import io.github.sudiptokumar.readme.domain.editor.HtmlShortcut
import io.github.sudiptokumar.readme.domain.editor.HtmlShortcuts
import io.github.sudiptokumar.readme.ui.theme.DISABLED_ACTION_ALPHA
import io.github.sudiptokumar.readme.ui.theme.mdColors

/**
 * HTML shortcut bar above the keyboard while editing an .html file (v1.0.7,
 * Karn request): tag pairs, close-tag helper and entities, replacing the
 * Markdown formatting bar which is wrong for HTML. One scrollable row of
 * monospace labels; Undo/Redo stay pinned at the end like [FormattingBar].
 */
@Composable
fun HtmlShortcutBar(
    onShortcut: (HtmlShortcut) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier,
    undoRedo: UndoRedoState = UndoRedoState(canUndo = true, canRedo = true),
) {
    val c = mdColors()
    Column(modifier = modifier.fillMaxWidth().background(c.secondarySurface)) {
        Spacer(
            modifier = Modifier.fillMaxWidth().height(1.dp).background(c.toolbarBorder),
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
                HtmlShortcuts.BAR.forEach { shortcut ->
                    TextButton(
                        onClick = { onShortcut(shortcut) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = labelOf(shortcut),
                            color = c.primaryText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
            IconButton(onClick = onUndo, enabled = undoRedo.canUndo, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Undo,
                    contentDescription = stringResource(R.string.format_undo),
                    tint = c.primaryText.let {
                        if (undoRedo.canUndo) it else it.copy(alpha = DISABLED_ACTION_ALPHA)
                    },
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(onClick = onRedo, enabled = undoRedo.canRedo, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Redo,
                    contentDescription = stringResource(R.string.format_redo),
                    tint = c.primaryText.let {
                        if (undoRedo.canRedo) it else it.copy(alpha = DISABLED_ACTION_ALPHA)
                    },
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

private fun labelOf(shortcut: HtmlShortcut): String = when (shortcut) {
    is HtmlShortcut.Tag -> "<${shortcut.tag}>"
    HtmlShortcut.CloseTag -> "</>"
    is HtmlShortcut.Snippet -> if (shortcut.text.startsWith("<!--")) "<!--" else shortcut.text
}
