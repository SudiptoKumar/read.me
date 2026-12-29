// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * **M-242.** The share sheet lists the app only when the type the sender puts on an `ACTION_SEND`
 * intent matches the manifest's `ACTION_SEND` filter. Some file managers label a `.md` file with a
 * generic or non-standard type rather than `text/markdown`, so the filter has to accept those too,
 * but not every type: an image must not list the app.
 *
 * Robolectric resolves intents against the merged manifest's intent filters, so these checks read
 * the filter that ships.
 */
@RunWith(RobolectricTestRunner::class)
class MainActivityShareFilterTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun shareResolvesToMainActivity(mimeType: String): Boolean {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, Uri.parse("content://m242/doc.md"))
            setPackage(context.packageName)
        }
        return context.packageManager.queryIntentActivities(intent, 0)
            .any { it.activityInfo.name == MainActivity::class.java.name }
    }

    @Test
    fun shareOfEachMarkdownTypeResolvesToMainActivity() {
        val types = listOf(
            "text/plain",
            "text/markdown",
            "application/octet-stream",
            "text/x-markdown",
            "text/x-web-markdown",
            "application/x-markdown",
        )
        val missing = types.filterNot(::shareResolvesToMainActivity)

        assertEquals("ACTION_SEND must resolve to MainActivity for every type", emptyList<String>(), missing)
    }

    @Test
    fun shareOfAnImageDoesNotResolveToMainActivity() {
        // Control: the positive cases above must come from the declared types, not from a filter
        // that matches everything.
        assertTrue("text/markdown must resolve", shareResolvesToMainActivity("text/markdown"))
        assertFalse("image/png must not resolve", shareResolvesToMainActivity("image/png"))
    }

    // ── S8-A115 (#33): "Open with" / "Edit with" from any file manager ─────────────────────────

    private fun opens(action: String, uri: Uri, mimeType: String?): Boolean {
        val intent = Intent(action).apply {
            if (mimeType == null) data = uri else setDataAndType(uri, mimeType)
            addCategory(Intent.CATEGORY_DEFAULT)
            setPackage(context.packageName)
        }
        return context.packageManager.queryIntentActivities(intent, 0)
            .any { it.activityInfo.name == MainActivity::class.java.name }
    }

    @Test
    fun viewAndEditOfMarkdownResolveForEveryTypeAndScheme() {
        val content = Uri.parse("content://pl.example.files/root/notes/readme.md")
        val file = Uri.parse("file:///storage/emulated/0/notes/readme.md")
        val misses = buildList {
            for (action in listOf(Intent.ACTION_VIEW, Intent.ACTION_EDIT)) {
                for (uri in listOf(content, file)) {
                    for (type in listOf("text/markdown", "text/x-markdown", "text/plain", "application/octet-stream")) {
                        if (!opens(action, uri, type)) add("$action $uri $type")
                    }
                }
            }
        }
        assertEquals(emptyList<String>(), misses)
    }

    @Test
    fun aMarkdownPathWithNoTypeResolvesButAnImageDoesNot() {
        assertTrue(opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/b.notes.md"), null))
        assertTrue(opens(Intent.ACTION_VIEW, Uri.parse("file:///sdcard/readme.md"), null))
        assertFalse(opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/photo.png"), null))
        assertFalse(opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/photo.png"), "image/png"))
    }

    @Test
    fun codeCsvAndHtmlPathsResolveWithNoType() {
        val names = listOf(
            "index.html", "style.css", "app.js", "main.py", "app.ts", "Main.kt", "data.csv",
            "data.tsv", "notes.txt", "config.json", "run.sh", "query.sql", "Main.java",
            "lib.rs", "index.php", "app.rb", "main.go", "ci.yml", "Cargo.toml", "Dockerfile",
            ".env", "INDEX.HTML", "MAIN.PY", "my.file.name.py", "Dockerfile.dev", ".envrc",
            ".env.local", "Makefile", "file.Py", "file.Html", "a.b.c.d.py",
        )
        val misses = names.filterNot { name ->
            opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/$name"), null)
        }
        assertEquals(emptyList<String>(), misses)
        // Deep bare names, and lookalikes that must not match.
        assertTrue(
            opens(
                Intent.ACTION_VIEW,
                Uri.parse("file:///storage/emulated/0/Download/Dockerfile"),
                null,
            ),
        )
        assertFalse(opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/NotDockerfile"), null))
        assertFalse(opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/copy"), null))
        assertFalse(opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/main.py.bak"), null))
    }

    /**
     * API 30 has no `android:pathSuffix`, so the simple-glob patterns alone must carry direct
     * open there: Android's glob has no backtracking (`.*` stops at the first occurrence of
     * the next literal), which is why the manifest carries one pattern per dot/slash count.
     * Odd mixed-case extensions (.pY) and names with more than four dots are the documented API 26-30
     * limit; those still open through the MIME-type filter or the in-app picker.
     */
    @Config(sdk = [30])
    @Test
    fun codePathsResolveWithNoTypeBeforePathSuffixExisted() {
        val uris = listOf(
            "content://pl.example.files/a/Dockerfile",
            "content://pl.example.files/a/my.file.name.py",
            "content://pl.example.files/a/Dockerfile.dev",
            "content://pl.example.files/a/.envrc",
            "content://pl.example.files/a/b.c.HTML",
            "content://pl.example.files/a/my.data.csv",
            "file:///storage/emulated/0/Download/Makefile",
        )
        val misses = uris.filterNot { opens(Intent.ACTION_VIEW, Uri.parse(it), null) }
        assertEquals(emptyList<String>(), misses)
        // The MIME route still covers the documented pre-31 gaps.
        assertTrue(
            opens(
                Intent.ACTION_VIEW,
                Uri.parse("content://pl.example.files/a/file.Py"),
                "text/x-python",
            ),
        )
    }

    @Test
    fun codeTypesResolveForViewAndShare() {
        val types = listOf(
            "text/html", "text/css", "text/javascript", "application/json", "text/csv",
            "text/x-csv", "application/csv", "text/comma-separated-values",
            "text/x-comma-separated-values", "application/vnd.ms-excel",
            "text/tab-separated-values", "text/x-python", "text/x-java-source",
        )
        val misses = types.filterNot { type ->
            opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/file"), type) &&
                shareResolvesToMainActivity(type)
        }
        assertEquals(emptyList<String>(), misses)
    }

    /**
     * CSV/TSV must open from a file manager (Karn, 1.0.7). A .csv carries many sender
     * labels in the wild, and a typed intent can never match the typeless extension
     * filter by path, so every common label is listed and a CSV/TSV-only any-type
     * path filter catches the rest.
     */
    @Test
    fun csvAndTsvResolveFromAFileManagerWhateverTheLabel() {
        // Every common CSV/TSV label, view and edit, content and file schemes.
        val types = listOf(
            "text/csv", "text/x-csv", "application/csv", "text/comma-separated-values",
            "text/x-comma-separated-values", "application/vnd.ms-excel",
            "text/tab-separated-values",
        )
        val typeMisses = buildList {
            for (action in listOf(Intent.ACTION_VIEW, Intent.ACTION_EDIT)) {
                for (uri in listOf(
                    Uri.parse("content://pl.example.files/a/data.csv"),
                    Uri.parse("file:///storage/emulated/0/Download/data.csv"),
                )) {
                    for (type in types) {
                        if (!opens(action, uri, type)) add("$action $uri $type")
                    }
                }
            }
        }
        assertEquals(emptyList<String>(), typeMisses)
        for (type in types) {
            assertTrue("$type share must resolve", shareResolvesToMainActivity(type))
        }

        // Generic or unknown label: the .csv/.tsv path alone must carry it.
        for (type in listOf("application/octet-stream", "application/x-unknown-label")) {
            for (name in listOf("data.csv", "data.tsv", "DATA.CSV", "my.data.tsv")) {
                assertTrue(
                    "$type $name must resolve",
                    opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/$name"), type),
                )
                assertTrue(
                    "$type $name edit must resolve",
                    opens(Intent.ACTION_EDIT, Uri.parse("content://pl.example.files/a/$name"), type),
                )
            }
        }

        // No label at all: extension only, every case and dot count the patterns cover.
        val names = listOf(
            "data.csv", "data.tsv", "DATA.CSV", "DATA.TSV",
            "my.data.csv", "my.data.tsv", "data.Csv", "data.Tsv",
        )
        val nameMisses = names.filterNot { name ->
            opens(Intent.ACTION_VIEW, Uri.parse("content://pl.example.files/a/$name"), null) &&
                opens(Intent.ACTION_EDIT, Uri.parse("content://pl.example.files/a/$name"), null)
        }
        assertEquals(emptyList<String>(), nameMisses)

        // Controls: the any-type path filter must not widen into other files.
        assertFalse(
            opens(
                Intent.ACTION_VIEW,
                Uri.parse("content://pl.example.files/a/photo.png"),
                "application/x-unknown-label",
            ),
        )
        assertFalse(
            opens(
                Intent.ACTION_VIEW,
                Uri.parse("content://pl.example.files/a/data"),
                "application/x-unknown-label",
            ),
        )
        assertFalse("image/png share must not resolve", shareResolvesToMainActivity("image/png"))

        // The shipped manifest itself carries the CSV/TSV claims.
        val manifest = File("src/main/AndroidManifest.xml").readText()
        for (claim in types + listOf("pathSuffix=\".csv\"", "pathSuffix=\".tsv\"")) {
            assertTrue("manifest must contain \"$claim\"", manifest.contains(claim))
        }
    }
}
