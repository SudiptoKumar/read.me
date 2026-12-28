// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.FileUriExposedException
import androidx.core.content.FileProvider
import java.io.File

/**
 * Open an HTML document in the user's default browser (an external app; read.me itself still
 * has no internet permission). A `content:` document's own URI is handed over with a read-only
 * grant, so linked CSS/JS/images beside it load when the browser can reach that folder - many
 * browsers block local linked files, which the preview note says honestly. A `file:` document
 * must never be handed over as-is: `startActivity` with a `file://` URI throws
 * [FileUriExposedException] on API 24+. It is converted through the FileProvider when the file
 * lives under a shared path, and otherwise (like an unsaved document) a copy is written to the
 * app cache and shared through the FileProvider instead; linked files cannot follow that copy.
 * read.me excludes itself from the chooser so "Browser" never loops back into read.me.
 * Returns false when no browser can take it.
 */
fun openHtmlInBrowser(context: Context, documentUri: Uri?, content: String, displayName: String): Boolean {
    val target = browserTarget(context, documentUri, content, displayName) ?: return false
    return try {
        context.startActivity(htmlBrowserIntent(context.packageName, target))
        true
    } catch (e: FileUriExposedException) {
        // Belt and braces: some other scheme slipped through as a raw file path. Retry once
        // with the cache copy rather than crashing.
        val copy = cacheCopyUri(context, content, displayName) ?: return false
        try {
            context.startActivity(htmlBrowserIntent(context.packageName, copy))
            true
        } catch (retry: ActivityNotFoundException) {
            false
        } catch (retry: SecurityException) {
            false
        } catch (retry: FileUriExposedException) {
            false
        }
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }
}

/**
 * The URI that may safely leave the app for [documentUri]: a `content:` URI as-is, a `file:`
 * URI converted through the FileProvider (null when the file is outside the shared paths, so
 * the caller falls back to a cache copy), and null for anything else. Split out for tests.
 */
fun browserTarget(context: Context, documentUri: Uri?, content: String, displayName: String): Uri? =
    when (documentUri?.scheme?.lowercase()) {
        "content" -> documentUri
        "file" -> documentUri?.let { fileProviderUri(context, it) }
            ?: cacheCopyUri(context, content, displayName)
        else -> cacheCopyUri(context, content, displayName)
    }

@Suppress("TooGenericExceptionCaught")
private fun fileProviderUri(context: Context, fileUri: Uri): Uri? = try {
    val path = fileUri.path ?: return null
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(path))
} catch (e: Exception) {
    // Outside the configured shared paths (the usual case for a file-manager document).
    null
}

/** The chooser intent for [target], with read.me itself excluded. Split out for tests. */
fun htmlBrowserIntent(packageName: String, target: Uri): Intent {
    val view = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(target, "text/html")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return Intent.createChooser(view, null).apply {
        putExtra(
            Intent.EXTRA_EXCLUDE_COMPONENTS,
            arrayOf(ComponentName(packageName, "$packageName.MainActivity")),
        )
    }
}

@Suppress("TooGenericExceptionCaught")
private fun cacheCopyUri(context: Context, content: String, displayName: String): Uri? = try {
    val dir = File(context.cacheDir, "html-preview").apply { mkdirs() }
    val safeName = displayName.substringAfterLast('/').substringAfterLast('\\')
        .takeIf { it.endsWith(".html", true) || it.endsWith(".htm", true) } ?: "index.html"
    val file = File(dir, safeName)
    file.writeText(content)
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
} catch (e: Exception) {
    null
}
