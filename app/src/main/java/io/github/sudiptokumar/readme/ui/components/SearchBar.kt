// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sudiptokumar.readme.R
import io.github.sudiptokumar.readme.ui.theme.ReadMeSpacing
import io.github.sudiptokumar.readme.ui.theme.mdColors

/**
 * Search bar for in-document search.
 *
 * Layout: text field (left) → match count display → prev/next navigation arrows → close button (right).
 * Match count shows as "(current+1) / total" (human-readable, 1-indexed display); with
 * [matchCountCapped] (the search stopped at its cap, S8-A94) the total reads "10,000+".
 * Prev/next buttons disabled when no matches.
 * All colors from design tokens (no hardcoded hex).
 *
 * M-301: opening the bar moves focus into the field and shows the keyboard, so typed text (or
 * TalkBack focus) lands in the query — not on the toolbar's Search button, and not in the editor
 * that may still hold input focus. A change of [focusRequestKey] (the toolbar's Search pressed
 * again while the bar is already open) does the same, putting focus back in the field.
 */
@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    query: String = "",
    onQueryChange: (String) -> Unit = {},
    matchCount: Int = 0,
    matchCountCapped: Boolean = false,
    currentIndex: Int = 0,
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    onClose: () -> Unit = {},
    focusRequestKey: Int = 0,
    // Find & replace (v1.0.7): second row, editor mode only. Reader keeps find only.
    replaceEnabled: Boolean = false,
    replacement: String = "",
    onReplacementChange: (String) -> Unit = {},
    caseSensitive: Boolean = false,
    onCaseSensitiveChange: (Boolean) -> Unit = {},
    onReplace: () -> Unit = {},
    onReplaceAll: () -> Unit = {},
) {
    val c = mdColors()
    val fieldFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(focusRequestKey) {
        fieldFocus.requestFocus()
        keyboard?.show()
    }
    Column(modifier = modifier.fillMaxWidth().background(c.primaryBackground)) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = ReadMeSpacing.sm,
                vertical = ReadMeSpacing.xs,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ReadMeSpacing.sm),
    ) {
        // Search text field (left)
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .focusRequester(fieldFocus),
            textStyle = TextStyle(
                color = c.primaryText,
                fontSize = 16.sp,
            ),
            // Single-line so Enter never inserts a newline into the query (which corrupted the
            // search term and dropped all matches). The IME shows a Search action that jumps to
            // the next match — results already update live as you type.
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onNext() }),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            c.secondarySurface,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                        )
                        .padding(horizontal = ReadMeSpacing.sm),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            color = c.secondaryText,
                            fontSize = 16.sp,
                        )
                    }
                    innerTextField()
                }
            },
        )

        // Match count (center-right)
        Text(
            text = when {
                matchCount > 0 && matchCountCapped ->
                    stringResource(R.string.search_match_count_capped, currentIndex + 1, matchCount)
                matchCount > 0 -> stringResource(R.string.search_match_count, currentIndex + 1, matchCount)
                else -> stringResource(R.string.search_match_count_none)
            },
            color = c.secondaryText,
            fontSize = 14.sp,
            modifier = Modifier.widthIn(min = 36.dp),
        )

        // Previous match button
        IconButton(
            onClick = onPrevious,
            enabled = matchCount > 0,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowUp,
                contentDescription = stringResource(R.string.search_previous_match_description),
                tint = if (matchCount > 0) {
                    c.primaryText
                } else {
                    c.secondaryText
                },
            )
        }

        // Next match button
        IconButton(
            onClick = onNext,
            enabled = matchCount > 0,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = stringResource(R.string.search_next_match_description),
                tint = if (matchCount > 0) {
                    c.primaryText
                } else {
                    c.secondaryText
                },
            )
        }

        // Close button (far right)
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(R.string.search_close_description),
                tint = c.primaryText,
            )
        }
    }
    if (replaceEnabled) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = ReadMeSpacing.sm,
                vertical = ReadMeSpacing.xs,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ReadMeSpacing.sm),
        ) {
            BasicTextField(
                value = replacement,
                onValueChange = onReplacementChange,
                modifier = Modifier.weight(1f).height(40.dp),
                textStyle = TextStyle(color = c.primaryText, fontSize = 16.sp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onReplace() }),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxSize()
                            .background(
                                c.secondarySurface,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                            )
                            .padding(horizontal = ReadMeSpacing.sm),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (replacement.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_replace_placeholder),
                                color = c.secondaryText,
                                fontSize = 16.sp,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            // Aa: match-case toggle, accent when on.
            androidx.compose.material3.TextButton(
                onClick = { onCaseSensitiveChange(!caseSensitive) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Text(
                    text = stringResource(R.string.search_case_label),
                    color = if (caseSensitive) c.accent else c.secondaryText,
                    fontSize = 15.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                )
            }
            androidx.compose.material3.TextButton(
                onClick = onReplace,
                enabled = query.isNotEmpty(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Text(
                    text = stringResource(R.string.search_replace),
                    color = if (query.isNotEmpty()) c.accent else c.secondaryText,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    maxLines = 1,
                )
            }
            androidx.compose.material3.TextButton(
                onClick = onReplaceAll,
                enabled = query.isNotEmpty(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Text(
                    text = stringResource(R.string.search_replace_all),
                    color = if (query.isNotEmpty()) c.accent else c.secondaryText,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }
    }
}
