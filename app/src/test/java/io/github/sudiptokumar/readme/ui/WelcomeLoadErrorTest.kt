// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import io.github.sudiptokumar.readme.ui.components.WelcomeScreen
import io.github.sudiptokumar.readme.ui.theme.DarkColorScheme
import io.github.sudiptokumar.readme.ui.theme.LocalMDColors
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * v1.0.8 (Karn): home stays clean. No permanent red "Couldn't open that file" line and no
 * "Supports .md, code, CSV and .txt files" footer. A failed open is a short toast only.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class WelcomeLoadErrorTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun homeShowsNoPermanentErrorOrSupportsFooter() {
        composeRule.setContent {
            CompositionLocalProvider(LocalMDColors provides DarkColorScheme) {
                WelcomeScreen()
            }
        }
        composeRule.onAllNodesWithText("Couldn't open that file").assertCountEquals(0)
        composeRule.onAllNodesWithText("Supports .md, code, CSV and .txt files").assertCountEquals(0)
    }
}
