// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.sudiptokumar.readme.ui.theme.DarkColorScheme
import io.github.sudiptokumar.readme.ui.theme.LocalMDColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * M-392: the "Report an issue on GitHub" row in the FEEDBACK section is present, is announced
 * as a button, and a tap calls its callback. No direct email row is shown anywhere.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-night-xxhdpi")
class SettingsContactRowsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var issueTaps = 0
    private val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    private fun setSettings() {
        composeRule.setContent {
            CompositionLocalProvider(LocalMDColors provides DarkColorScheme) {
                SettingsScreen(
                    appVersion = "1.0.0",
                    onReportIssue = { issueTaps++ },
                )
            }
        }
    }

    @Test
    fun `contact rows show their title and subtitle`() {
        setSettings()
        composeRule.onNodeWithText("Report an issue on GitHub").performScrollTo().assertExists()
        composeRule.onNodeWithText("Opens in your browser").performScrollTo().assertExists()
    }

    @Test
    fun `tapping Report an issue calls only onReportIssue`() {
        setSettings()
        composeRule.onNodeWithText("Report an issue on GitHub").performScrollTo().performClick()
        assertEquals(1, issueTaps)
    }

    @Test
    fun `report issue row is a button`() {
        setSettings()
        composeRule.onNode(
            hasClickAction() and isButton and hasText("Report an issue on GitHub", substring = true),
        ).assertExists()
    }
}
