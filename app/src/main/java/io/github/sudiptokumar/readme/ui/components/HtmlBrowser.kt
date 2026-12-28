// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Open an HTML document in the user's default browser (an external app; read.me itself still
 * has no internet permission). The document's own URI is handed over with a read-only grant, so
 * linked CSS/JS/images beside it load when the browser can reach that folder - many browsers
 * block local linked files, which the preview note says honestly. An unsaved document has no
 * URI, so a copy is written to the app cache and shared through the FileProvider instead;
 * linked files cannot follow that copy. read.me excludes itself from the chooser so "Browser"
 * never loops back into read.me. Returns false when no browser can take it.
 */
fun openHtmlInBrowser(context: Context, documentUri: Uri?, content: String, displayName: String): Boolean {
    val target = documentUri ?: cacheCopyUri(context, content, displayName) ?: return false
    val intent = htmlBrowserIntent(context.packageName, target)
    return try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }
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
