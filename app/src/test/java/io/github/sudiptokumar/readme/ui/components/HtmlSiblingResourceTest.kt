// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import android.net.Uri
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The HTML preview may only read files beside the document, never arbitrary URIs. */
@RunWith(RobolectricTestRunner::class)
class HtmlSiblingResourceTest {

    private val document = Uri.parse("content://pl.example.files/site/index.html")

    @Test
    fun siblingsAndSubfolderAssetsAreAllowed() {
        assertTrue(isSiblingResource(document, Uri.parse("content://pl.example.files/site/style.css")))
        assertTrue(isSiblingResource(document, Uri.parse("content://pl.example.files/site/css/style.css")))
        assertTrue(isSiblingResource(document, document))
    }

    @Test
    fun otherFoldersAuthoritiesAndTraversalAreRefused() {
        assertFalse(isSiblingResource(document, Uri.parse("content://pl.example.files/other/secret.txt")))
        assertFalse(isSiblingResource(document, Uri.parse("content://pl.example.files/site/../secret.txt")))
        assertFalse(isSiblingResource(document, Uri.parse("content://other.provider/site/style.css")))
        assertFalse(isSiblingResource(document, Uri.parse("file:///site/style.css")))
        assertFalse(isSiblingResource(null, Uri.parse("content://pl.example.files/site/style.css")))
    }

    @Test
    fun aRootDocumentHasOnlyRootSiblings() {
        val root = Uri.parse("content://pl.example.files/index.html")
        assertTrue(isSiblingResource(root, Uri.parse("content://pl.example.files/style.css")))
        assertFalse(isSiblingResource(root, Uri.parse("content://pl.example.files/other/secret.txt")))
    }
}
