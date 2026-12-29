// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The browser route: a read-only grant to an external app, read.me excluded from the chooser. */
@RunWith(RobolectricTestRunner::class)
class HtmlBrowserIntentTest {

    @Test
    fun chooserCarriesReadGrantAndExcludesReadMe() {
        val target = Uri.parse("content://pl.example.files/index.html")
        val chooser = htmlBrowserIntent("io.github.sudiptokumar.readme", target)

        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        val view = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertEquals(Intent.ACTION_VIEW, view?.action)
        assertEquals(target, view?.data)
        assertEquals("text/html", view?.type)
        assertTrue(
            (view?.flags ?: 0) and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0,
        )
        val excluded = chooser.getParcelableArrayExtra(Intent.EXTRA_EXCLUDE_COMPONENTS)
        assertEquals(1, excluded?.size)
        assertEquals(
            "io.github.sudiptokumar.readme.MainActivity",
            (excluded?.first() as android.content.ComponentName).className,
        )
    }

    @Test
    fun aFileUriIsNeverHandedToTheBrowserAsIs() {
        // Regression: startActivity with a file:// URI throws FileUriExposedException.
        val context: Context = ApplicationProvider.getApplicationContext()
        val file = Uri.parse("file:///storage/emulated/0/Download/index.html")
        val target = browserTarget(context, file, "<p>hi</p>", "index.html")
        assertNotEquals("file", target?.scheme)
        assertEquals("content", target?.scheme)
        // An unsaved document takes the same cache-copy route. (Same test/context:
        // FileProvider caches its roots per authority, so a second Robolectric
        // sandbox with a different cache dir cannot reuse it.)
        assertEquals(
            "content",
            browserTarget(context, null, "<p>hi</p>", "index.html")?.scheme,
        )
    }

    @Test
    fun aContentUriPassesThrough() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val content = Uri.parse("content://pl.example.files/index.html")
        assertEquals(content, browserTarget(context, content, "<p>hi</p>", "index.html"))
    }
}
